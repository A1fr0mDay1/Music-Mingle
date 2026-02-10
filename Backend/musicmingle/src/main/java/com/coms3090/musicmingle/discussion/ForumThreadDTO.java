// ForumThreadDTO.java
package com.coms3090.musicmingle.discussion;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class ForumThreadDTO {
    private Long id;
    private String title;
    private Long categoryId;
    private String categoryName;
    private String createdBy;
    private Date createdAt;
    private List<ForumPostDTO> posts;

    // Default constructor
    public ForumThreadDTO() {}

    // Full constructor
    public ForumThreadDTO(Long id, String title, Long categoryId, String categoryName,
                          String createdBy, Date createdAt) {
        this.id = id;
        this.title = title;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    // Static factory method for minimal thread information
    public static ForumThreadDTO fromEntityMinimal(ForumThread thread) {
        return new ForumThreadDTO(
                thread.getId(),
                thread.getTitle(),
                thread.getCategory().getId(),
                thread.getCategory().getName(),
                thread.getCreatedBy(),
                thread.getCreatedAt()
        );
    }

    // Static factory method for thread with posts
    // Only use when you have an active Hibernate session
    public static ForumThreadDTO fromEntityWithPosts(ForumThread thread) {
        ForumThreadDTO dto = new ForumThreadDTO(
                thread.getId(),
                thread.getTitle(),
                thread.getCategory().getId(),
                thread.getCategory().getName(),
                thread.getCreatedBy(),
                thread.getCreatedAt()
        );

        // Convert posts to DTOs if they're loaded
        if (thread.getPosts() != null) {
            dto.setPosts(thread.getPosts().stream()
                    .map(ForumPostDTO::fromEntity)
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public List<ForumPostDTO> getPosts() {
        return posts;
    }

    public void setPosts(List<ForumPostDTO> posts) {
        this.posts = posts;
    }
}