package com.coms3090.musicmingle.discussion;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "forum_categories")
@Schema(description = "Forum category information")
public class ForumCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Unique identifier of the forum category")
    private Long id;

    @Column(nullable = false)
    @Schema(description = "Name of the forum category", example = "General Discussion")
    private String name;

    @Column
    @Schema(description = "Description of the forum category", example = "Talk about anything music-related")
    private String description;

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL)
    @Schema(description = "Threads in this category")
    private List<ForumThread> threads;
    // Getters and Setters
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

    public List<ForumThread> getThreads() {
        return threads;
    }

    public void setThreads(List<ForumThread> threads) {
        this.threads = threads;
    }
}