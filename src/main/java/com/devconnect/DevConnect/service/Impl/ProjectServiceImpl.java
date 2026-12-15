package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.mapper.SkillResolver;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMapper projectMapper;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            ProjectMapper projectMapper,
            SkillResolver skillResolver) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMapper = projectMapper;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectMapper.toResponseList(projectRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        Project project = findProjectOrThrow(id);
        return projectMapper.toResponse(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Skill query parameter must not be blank");
        }
        List<Project> projects = projectRepository.findBySkillName(skill.trim());
        return projectMapper.toResponseList(projects);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }
        List<Project> projects = projectRepository.findByDeveloperId(developerId);
        return projectMapper.toResponseList(projects);
    }

    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO dto) {
        Developer owner = findDeveloperOrThrow(dto.getOwnerId());

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperId(
                dto.getProjectTitle(), owner.getDeveloperId())) {
            throw new DuplicateResourceException(
                    "Owner already has a project titled '" + dto.getProjectTitle() + "'");
        }

        List<Skill> techStack = skillResolver.resolveSkillsByIds(dto.getTechStackIds());
        Project project = projectMapper.toEntity(dto, owner, techStack);
        synchronizeMembers(project, dto.getMembers());

        Project savedProject = projectRepository.save(project);
        return projectMapper.toResponse(savedProject);
    }

    @Override
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO dto) {
        Project existing = findProjectOrThrow(id);
        Developer owner = findDeveloperOrThrow(dto.getOwnerId());

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                dto.getProjectTitle(), owner.getDeveloperId(), id)) {
            throw new DuplicateResourceException(
                    "Owner already has another project titled '" + dto.getProjectTitle() + "'");
        }

        List<Skill> techStack = skillResolver.resolveSkillsByIds(dto.getTechStackIds());
        projectMapper.applyFullUpdate(existing, dto, owner, techStack);
        synchronizeMembers(existing, dto.getMembers());

        Project savedProject = projectRepository.saveAndFlush(existing);
        return projectMapper.toResponse(savedProject);
    }

    @Override
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO dto) {
        Project existing = findProjectOrThrow(id);

        if (dto.hasProjectTitle()) {
            existing.setProjectTitle(SkillResolver.requireNonBlank(dto.getProjectTitle(), "projectTitle"));
        }
        if (dto.hasDescription()) {
            existing.setDescription(SkillResolver.requireNonBlank(dto.getDescription(), "description"));
        }
        if (dto.hasOwnerId()) {
            if (dto.getOwnerId() == null) {
                throw new BadRequestException("ownerId must not be null");
            }
            existing.setOwner(findDeveloperOrThrow(dto.getOwnerId()));
        }

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                existing.getProjectTitle(), existing.getOwner().getDeveloperId(), id)) {
            throw new DuplicateResourceException(
                    "Owner already has another project titled '" + existing.getProjectTitle() + "'");
        }

        if (dto.hasGithubUrl()) {
            existing.setGithubUrl(dto.getGithubUrl());
        }
        if (dto.hasTechStackIds()) {
            existing.setTechStack(skillResolver.resolveSkillsByIds(dto.getTechStackIds()));
        }
        if (dto.hasMembers()) {
            synchronizeMembers(existing, dto.getMembers());
        }

        Project savedProject = projectRepository.saveAndFlush(existing);
        return projectMapper.toResponse(savedProject);
    }

    private Project findProjectOrThrow(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    /**
     * Synchronizes project members in place so existing members keep their rows/timestamps
     * while removed members are orphaned and new members are added without triggering
     * unique constraint collisions on (developer_id, project_id).
     */
    private void synchronizeMembers(Project project, List<ProjectMemberRequestDTO> memberDTOs) {
        Map<Long, ProjectMemberRole> desiredRoles = new LinkedHashMap<>();
        if (memberDTOs != null) {
            for (ProjectMemberRequestDTO memberDTO : memberDTOs) {
                if (memberDTO == null || memberDTO.getDeveloperId() == null || memberDTO.getRole() == null) {
                    throw new BadRequestException("Each project member must specify developerId and role");
                }
                if (desiredRoles.containsKey(memberDTO.getDeveloperId())) {
                    throw new DuplicateResourceException(
                            "Duplicate member developerId " + memberDTO.getDeveloperId() + " in request");
                }
                desiredRoles.put(memberDTO.getDeveloperId(), memberDTO.getRole());
            }
        }

        List<ProjectMember> currentMembers = project.getMembers();
        if (currentMembers != null) {
            Iterator<ProjectMember> iterator = currentMembers.iterator();
            while (iterator.hasNext()) {
                ProjectMember current = iterator.next();
                Long devId = current.getDeveloper().getDeveloperId();
                if (!desiredRoles.containsKey(devId)) {
                    iterator.remove();
                } else {
                    current.setRole(desiredRoles.remove(devId));
                }
            }
        }

        for (Map.Entry<Long, ProjectMemberRole> entry : desiredRoles.entrySet()) {
            Developer memberDeveloper = findDeveloperOrThrow(entry.getKey());
            ProjectMember newMember = new ProjectMember(memberDeveloper, project, entry.getValue());
            project.addMembers(List.of(newMember));
        }
    }
}
