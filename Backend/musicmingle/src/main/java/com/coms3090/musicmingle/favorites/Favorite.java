package com.coms3090.musicmingle.favorites;

import jakarta.persistence.*;

@Entity
@Table(name = "favorites")
public class Favorite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userId;
    private String trackId;
    private String title;
    private String artist;
    private String albumCover;
    @Column(length = 2000)
    private String previewUrl;
    private String dateAdded;

    // Default constructor required by JPA
    public Favorite() {
    }

    public Favorite(String userId, String trackId, String title, String artist,
                    String albumCover, String previewUrl, String dateAdded) {
        this.userId = userId;
        this.trackId = trackId;
        this.title = title;
        this.artist = artist;
        this.albumCover = albumCover;
        this.previewUrl = previewUrl;
        this.dateAdded = dateAdded;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getTrackId() {
        return trackId;
    }

    public void setTrackId(String trackId) {
        this.trackId = trackId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public String getAlbumCover() {
        return albumCover;
    }

    public void setAlbumCover(String albumCover) {
        this.albumCover = albumCover;
    }

    public String getPreviewUrl() {
        return previewUrl;
    }

    public void setPreviewUrl(String previewUrl) {
        this.previewUrl = previewUrl;
    }

    public String getDateAdded() {
        return dateAdded;
    }

    public void setDateAdded(String dateAdded) {
        this.dateAdded = dateAdded;
    }
}