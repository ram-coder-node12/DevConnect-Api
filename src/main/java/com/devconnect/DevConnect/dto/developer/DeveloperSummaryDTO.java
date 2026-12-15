package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;

/**
 * Bounded summary DTO representing a Developer inside related resource responses
 * (such as ProjectResponseDTO.owner) without exposing nested entity graphs.
 */
public class DeveloperSummaryDTO {

    private Long id;
    private String name;
    private String email;
    private String githubUrl;

    public DeveloperSummaryDTO() {}

    public DeveloperSummaryDTO(Long id, String name, String email, String githubUrl) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.githubUrl = githubUrl;
    }

    public static DeveloperSummaryDTO from(Developer developer) {
        if (developer == null) {
            return null;
        }
        return new DeveloperSummaryDTO(
                developer.getDeveloperId(),
                developer.getName(),
                developer.getEmail(),
                developer.getGitHubURL()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }
}
