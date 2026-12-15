package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;
import java.time.LocalDateTime;
import java.util.List;

public class ProjectResponseDTO {
    private Long id;
    private String projectTitle;
    private String description;
    private Long ownerId;
    private String ownerName;
    private List<String> techStack;
    private String githubUrl;
    private LocalDateTime createdAt;

    public static ProjectResponseDTO from(Project p) {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.id = p.getProjectId();
        dto.projectTitle = p.getProjectTitle();
        dto.description = p.getDescription();
        dto.ownerId = p.getOwner().getDeveloperId();
        dto.ownerName = p.getOwner().getName();
        dto.techStack = p.getTechStack() == null ? List.of() : p.getTechStack().stream()
                .map(s -> s.getName()).sorted(String.CASE_INSENSITIVE_ORDER).toList();
        dto.githubUrl = p.getGithubUrl();
        dto.createdAt = p.getCreatedAt();
        return dto;
    }

    public Long getId() { return id; }
    public String getProjectTitle() { return projectTitle; }
    public String getDescription() { return description; }
    public Long getOwnerId() { return ownerId; }
    public String getOwnerName() { return ownerName; }
    public List<String> getTechStack() { return techStack; }
    public String getGithubUrl() { return githubUrl; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
