package com.devconnect.DevConnect.dto.project;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Request DTO for partial project updates (PATCH /api/v1/projects/{id}).
 * Tracks field presence via setters so omitted JSON fields remain unchanged:
 * - Omitted field -> unchanged
 * - Explicit null on nullable optional field (githubUrl) -> cleared to null
 * - Explicit null on required fields (projectTitle, description, ownerId) -> rejected with 400 Bad Request
 * - techStackIds / members omitted -> unchanged; empty list or explicit null -> cleared
 */
public class PatchProjectRequestDTO {

    @Size(min = 2, max = 150, message = "Project title must be between 2 and 150 characters")
    private String projectTitle;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    private Long ownerId;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    private List<Long> techStackIds;

    @Valid
    private List<ProjectMemberRequestDTO> members;

    @JsonIgnore
    private boolean projectTitleProvided;
    @JsonIgnore
    private boolean descriptionProvided;
    @JsonIgnore
    private boolean ownerIdProvided;
    @JsonIgnore
    private boolean githubUrlProvided;
    @JsonIgnore
    private boolean techStackIdsProvided;
    @JsonIgnore
    private boolean membersProvided;

    public PatchProjectRequestDTO() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
        this.projectTitleProvided = true;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionProvided = true;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdProvided = true;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        this.githubUrlProvided = true;
    }

    public List<Long> getTechStackIds() {
        return techStackIds;
    }

    public void setTechStackIds(List<Long> techStackIds) {
        this.techStackIds = techStackIds;
        this.techStackIdsProvided = true;
    }

    public List<ProjectMemberRequestDTO> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequestDTO> members) {
        this.members = members;
        this.membersProvided = true;
    }

    public boolean hasProjectTitle() {
        return projectTitleProvided;
    }

    public boolean hasDescription() {
        return descriptionProvided;
    }

    public boolean hasOwnerId() {
        return ownerIdProvided;
    }

    public boolean hasGithubUrl() {
        return githubUrlProvided;
    }

    public boolean hasTechStackIds() {
        return techStackIdsProvided;
    }

    public boolean hasMembers() {
        return membersProvided;
    }
}
