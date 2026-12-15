package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Maps Project entities to and from Project request/response DTOs.
 */
@Component
public class ProjectMapper {

    public Project toEntity(CreateProjectRequestDTO dto, Developer owner, List<Skill> techStack) {
        Project project = new Project();
        project.setProjectTitle(dto.getProjectTitle());
        project.setDescription(dto.getDescription());
        project.setOwner(owner);
        project.setGithubUrl(dto.getGithubUrl());
        project.setTechStack(techStack);
        return project;
    }

    public void applyFullUpdate(
            Project project,
            UpdateProjectRequestDTO dto,
            Developer owner,
            List<Skill> techStack) {
        project.setProjectTitle(dto.getProjectTitle());
        project.setDescription(dto.getDescription());
        project.setOwner(owner);
        project.setGithubUrl(dto.getGithubUrl());
        project.setTechStack(techStack);
    }

    public ProjectResponseDTO toResponse(Project project) {
        return ProjectResponseDTO.from(project);
    }

    public List<ProjectResponseDTO> toResponseList(List<Project> projects) {
        return projects.stream()
                .map(ProjectResponseDTO::from)
                .collect(Collectors.toList());
    }
}
