package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectMemberRole;
import jakarta.validation.constraints.NotNull;

/**
 * Request item representing a project team member assignment by developer ID and role.
 */
public class ProjectMemberRequestDTO {

    @NotNull(message = "Member developerId is required")
    private Long developerId;

    @NotNull(message = "Member role is required")
    private ProjectMemberRole role;

    public ProjectMemberRequestDTO() {}

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public ProjectMemberRole getRole() {
        return role;
    }

    public void setRole(ProjectMemberRole role) {
        this.role = role;
    }
}
