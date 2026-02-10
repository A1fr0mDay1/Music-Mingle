package com.example.musicmingle;

public class ForumThread {
    private Long id;
    private String title;
    private String createdBy;
    private String createdAt;

    public ForumThread(Long id, String title, String createdBy, String createdAt) {
        this.id = id;
        this.title = title;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }

    public void setTitle(String title) { this.title = title; }

    public String getCreatedBy() { return createdBy; }

    public String getCreatedAt() { return createdAt; }
}