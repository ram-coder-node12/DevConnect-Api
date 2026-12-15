package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.mapper.SkillResolver;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final DeveloperMapper developerMapper;
    private final SkillResolver skillResolver;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            DeveloperMapper developerMapper,
            SkillResolver skillResolver) {
        this.developerRepository = developerRepository;
        this.developerMapper = developerMapper;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerMapper.toResponseList(developerRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer = findDeveloperOrThrow(developerId);
        return developerMapper.toResponse(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Skill query parameter must not be blank");
        }
        List<Developer> developers = developerRepository.getDeveloperBySkill(skill.trim());
        return developerMapper.toResponseList(developers);
    }

    @Override
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO dto) {
        if (developerRepository.existsByEmailOrPhoneNumber(dto.getEmail(), dto.getPhoneNumber())) {
            throw new DuplicateResourceException(
                    "A developer with this email or phone number already exists");
        }

        List<Skill> skills = skillResolver.resolveSkillsByIds(dto.getSkillIds());
        Developer newDeveloper = developerMapper.toEntity(dto, skills);
        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return developerMapper.toResponse(savedDeveloper);
    }

    @Override
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO dto) {
        Developer existing = findDeveloperOrThrow(developerId);
        ensureUniqueCredentials(dto.getEmail(), dto.getPhoneNumber(), developerId);

        List<Skill> skills = skillResolver.resolveSkillsByIds(dto.getSkillIds());
        developerMapper.applyFullUpdate(existing, dto, skills);

        Developer savedDeveloper = developerRepository.saveAndFlush(existing);
        return developerMapper.toResponse(savedDeveloper);
    }

    @Override
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO dto) {
        Developer existing = findDeveloperOrThrow(developerId);

        if (dto.hasName()) {
            existing.setName(SkillResolver.requireNonBlank(dto.getName(), "name"));
        }
        if (dto.hasEmail()) {
            String email = SkillResolver.requireNonBlank(dto.getEmail(), "email");
            if (developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
                throw new DuplicateResourceException(
                        "A developer with email '" + email + "' already exists");
            }
            existing.setEmail(email);
        }
        if (dto.hasPhoneNumber()) {
            String phone = SkillResolver.requireNonBlank(dto.getPhoneNumber(), "phoneNumber");
            if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phone, developerId)) {
                throw new DuplicateResourceException(
                        "A developer with phone number '" + phone + "' already exists");
            }
            existing.setPhoneNumber(phone);
        }
        if (dto.hasBio()) {
            existing.setBio(SkillResolver.requireNonBlank(dto.getBio(), "bio"));
        }
        if (dto.hasGithubUrl()) {
            existing.setGitHubURL(dto.getGithubUrl());
        }
        if (dto.hasLinkedInUrl()) {
            existing.setLinkedInURL(dto.getLinkedInUrl());
        }
        if (dto.hasYearsOfExperience()) {
            existing.setYearsOfExperience(dto.getYearsOfExperience());
        }
        if (dto.hasSkillIds()) {
            existing.setSkills(skillResolver.resolveSkillsByIds(dto.getSkillIds()));
        }

        Developer savedDeveloper = developerRepository.saveAndFlush(existing);
        return developerMapper.toResponse(savedDeveloper);
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    private void ensureUniqueCredentials(String email, String phoneNumber, Long developerId) {
        if (developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
            throw new DuplicateResourceException(
                    "A developer with email '" + email + "' already exists");
        }
        if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new DuplicateResourceException(
                    "A developer with phone number '" + phoneNumber + "' already exists");
        }
    }
}
