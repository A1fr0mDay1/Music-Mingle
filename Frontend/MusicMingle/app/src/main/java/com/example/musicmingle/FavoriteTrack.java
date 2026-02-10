package com.example.musicmingle;

public class FavoriteTrack {
    private String trackId;
    private String title;
    private String artist;
    private String albumCover;
    private String previewUrl;

    public FavoriteTrack() {}

    public FavoriteTrack(String trackId, String title, String artist, String albumCover, String previewUrl) {
        this.trackId = trackId;
        this.title = title;
        this.artist = artist;
        this.albumCover = albumCover;
        this.previewUrl = previewUrl;
    }

    public String getTrackId() {
        return trackId;
    }

    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    public String getAlbumCover() {
        return albumCover;
    }

    public String getPreviewUrl() {
        return previewUrl;
    }
}
