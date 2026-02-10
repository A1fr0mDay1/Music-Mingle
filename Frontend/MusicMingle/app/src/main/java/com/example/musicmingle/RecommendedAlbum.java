package com.example.musicmingle;

public class RecommendedAlbum {
    private Long id;
    private String title;
    private String artist;
    private String genre;
    private int releaseYear;
    private int trackCount;
    private String albumCoverUrl;

    public RecommendedAlbum() {}

    public RecommendedAlbum(Long id, String title, String artist, String genre, int releaseYear, int trackCount, String albumCoverUrl) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.genre = genre;
        this.releaseYear = releaseYear;
        this.trackCount = trackCount;
        this.albumCoverUrl = albumCoverUrl;
    }

    // getters
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getArtist() { return artist; }
    public String getGenre() { return genre; }
    public int getReleaseYear() { return releaseYear; }
    public int getTrackCount() { return trackCount; }
    public String getAlbumCoverUrl() { return albumCoverUrl; }
}