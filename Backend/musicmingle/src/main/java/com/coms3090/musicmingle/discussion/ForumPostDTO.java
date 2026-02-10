// ForumPostDTO.java
package com.coms3090.musicmingle.discussion;

import java.util.Date;

public class ForumPostDTO {
    private Long id;
    private Long threadId;
    private String content;
    private String postedBy;
    private Date postedAt;

    // Default constructor
    public ForumPostDTO() {}

    // Full constructor
    public ForumPostDTO(Long id, Long threadId, String content, String postedBy, Date postedAt) {
        this.id = id;
        this.threadId = threadId;
        this.content = content;
        this.postedBy = postedBy;
        this.postedAt = postedAt;
    }

    // Static factory method
    public static ForumPostDTO fromEntity(ForumPost post) {
        return new ForumPostDTO(
                post.getId(),
                post.getThread().getId(),
                post.getContent(),
                post.getPostedBy(),
                post.getPostedAt()
        );
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getThreadId() {
        return threadId;
    }

    public void setThreadId(Long threadId) {
        this.threadId = threadId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getPostedBy() {
        return postedBy;
    }

    public void setPostedBy(String postedBy) {
        this.postedBy = postedBy;
    }

    public Date getPostedAt() {
        return postedAt;
    }

    public void setPostedAt(Date postedAt) {
        this.postedAt = postedAt;
    }
}