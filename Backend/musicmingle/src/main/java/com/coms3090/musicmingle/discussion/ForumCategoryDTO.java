// ForumCategoryDTO.java
package com.coms3090.musicmingle.discussion;

import java.util.List;
import java.util.stream.Collectors;

public class ForumCategoryDTO {
    private Long id;
    private String name;
    private String description;
    private List<ForumThreadDTO> threads;

    // Basic constructor
    public ForumCategoryDTO() {}

    // Full constructor
    public ForumCategoryDTO(Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    // Static factory method to convert from entity with minimal data
    public static ForumCategoryDTO fromEntity(ForumCategory category) {
        return new ForumCategoryDTO(
                category.getId(),
                category.getName(),
                category.getDescription()
        );
    }

    // Static factory method to convert from entity with thread data
    // Only use this when you have an active Hibernate session
    public static ForumCategoryDTO fromEntityWithThreads(ForumCategory category) {
        ForumCategoryDTO dto = new ForumCategoryDTO(
                category.getId(),
                category.getName(),
                category.getDescription()
        );

        // Convert threads to DTOs if they're loaded
        if (category.getThreads() != null) {
            dto.setThreads(category.getThreads().stream()
                    .map(ForumThreadDTO::fromEntityMinimal)
                    .collect(Collectors.toList()));
        }

        return dto;
    }

    // Getters and setters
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<ForumThreadDTO> getThreads() {
        return threads;
    }

    public void setThreads(List<ForumThreadDTO> threads) {
        this.threads = threads;
    }
}