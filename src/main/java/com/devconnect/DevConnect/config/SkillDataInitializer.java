package com.devconnect.DevConnect.config;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds a starter catalog of skills on first startup when the skills table is empty,
 * so Developer skillIds and Project techStackIds can be referenced immediately.
 */
@Component
public class SkillDataInitializer implements CommandLineRunner {

    private final SkillRepository skillRepository;

    public SkillDataInitializer(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    public void run(String... args) {
        if (skillRepository.count() > 0) {
            return;
        }

        skillRepository.saveAll(List.of(
                new Skill("Java", "Backend"),
                new Skill("Spring Boot", "Backend"),
                new Skill("PostgreSQL", "Database"),
                new Skill("React", "Frontend"),
                new Skill("TypeScript", "Frontend"),
                new Skill("Docker", "DevOps"),
                new Skill("Python", "Backend"),
                new Skill("Node.js", "Backend")
        ));
    }
}
