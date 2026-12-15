package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Shared helper for resolving Skill IDs via SkillRepository and validating required patch strings.
 */
@Component
public class SkillResolver {

    private final SkillRepository skillRepository;

    public SkillResolver(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    /**
     * Resolves a list of skill IDs from the database while preserving order and removing duplicates.
     * Throws ResourceNotFoundException if any requested skill ID does not exist.
     */
    public List<Skill> resolveSkillsByIds(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }

        Set<Long> uniqueIds = new LinkedHashSet<>();
        for (Long id : skillIds) {
            if (id == null) {
                throw new BadRequestException("Skill IDs must not contain null entries");
            }
            uniqueIds.add(id);
        }

        List<Skill> found = skillRepository.findAllById(uniqueIds);
        Map<Long, Skill> byId = new LinkedHashMap<>();
        for (Skill skill : found) {
            byId.put(skill.getId(), skill);
        }

        List<Skill> orderedSkills = new ArrayList<>(uniqueIds.size());
        for (Long id : uniqueIds) {
            Skill skill = byId.get(id);
            if (skill == null) {
                throw new ResourceNotFoundException("Skill", "id", id);
            }
            orderedSkills.add(skill);
        }
        return orderedSkills;
    }

    /**
     * Validates that an explicitly provided required string value in a PATCH request is non-null and non-blank.
     */
    public static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException(fieldName + " must not be null or blank");
        }
        return value;
    }
}
