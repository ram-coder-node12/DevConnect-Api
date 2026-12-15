package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    boolean existsByProjectTitleIgnoreCaseAndOwnerDeveloperId(String projectTitle, Long ownerId);

    boolean existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
            String projectTitle,
            Long ownerId,
            Long projectId
    );

    /**
     * Custom JPQL query for skill-based project search against the techStack relationship.
     * Uses DISTINCT so a project is returned once even if multiple joins match.
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> findBySkillName(@Param("skillName") String skillName);

    /**
     * Custom JPQL query to fetch all projects a developer owns or participates in as a member.
     */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m " +
            "WHERE p.owner.developerId = :developerId OR m.developer.developerId = :developerId")
    List<Project> findByDeveloperId(@Param("developerId") Long developerId);
}
