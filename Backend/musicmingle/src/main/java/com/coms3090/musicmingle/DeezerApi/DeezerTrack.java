package com.coms3090.musicmingle.DeezerApi;

public class DeezerTrack {
    private final String id;
    private final String title;
    private final String artist;
    private final String previewUrl;
    private final String albumCover;

    public DeezerTrack(String id, String title, String artist, String previewUrl, String albumCover) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.previewUrl = previewUrl;
        this.albumCover = albumCover;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    public String getPreviewUrl() {
        return previewUrl;
    }

    public String getAlbumCover() {
        return albumCover;
    }

    @Override
    public String toString() {
        return title + " by " + artist;
    }
}