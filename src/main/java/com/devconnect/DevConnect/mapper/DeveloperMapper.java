package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Maps Developer entities to and from Developer request/response DTOs.
 */
@Component
public class DeveloperMapper {

    public Developer toEntity(CreateDeveloperRequestDTO dto, List<Skill> skills) {
        Developer developer = new Developer();
        developer.setName(dto.getName());
        developer.setEmail(dto.getEmail());
        developer.setPhoneNumber(dto.getPhoneNumber());
        developer.setBio(dto.getBio());
        developer.setGitHubURL(dto.getGithubUrl());
        developer.setLinkedInURL(dto.getLinkedInUrl());
        developer.setYearsOfExperience(dto.getYearsOfExperience());
        developer.setSkills(skills);
        return developer;
    }

    public void applyFullUpdate(Developer developer, UpdateDeveloperRequestDTO dto, List<Skill> skills) {
        developer.setName(dto.getName());
        developer.setEmail(dto.getEmail());
        developer.setPhoneNumber(dto.getPhoneNumber());
        developer.setBio(dto.getBio());
        developer.setGitHubURL(dto.getGithubUrl());
        developer.setLinkedInURL(dto.getLinkedInUrl());
        developer.setYearsOfExperience(dto.getYearsOfExperience());
        developer.setSkills(skills);
    }

    public DeveloperResponseDTO toResponse(Developer developer) {
        return DeveloperResponseDTO.from(developer);
    }

    public List<DeveloperResponseDTO> toResponseList(List<Developer> developers) {
        return developers.stream()
                .map(DeveloperResponseDTO::from)
                .collect(Collectors.toList());
    }
}
