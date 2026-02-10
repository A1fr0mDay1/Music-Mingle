package com.coms3090.musicmingle.albums.trackList;

import com.coms3090.musicmingle.albums.AlbumInfo;
import com.coms3090.musicmingle.lists.AttributedContainer;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

import java.util.List;

@Entity
public class Song {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private int lengthInSeconds; // Store duration in seconds for consistency

    @ManyToOne
    @JsonBackReference
    @JoinColumn(name = "album_id", nullable = false)
    private AlbumInfo album;

    @OneToMany(mappedBy = "song")
    private List<AttributedContainer> attributions;

    public Song() {}

    public Song(String name, int lengthInSeconds, AlbumInfo album) {
        this.name = name;
        this.lengthInSeconds = lengthInSeconds;
        this.album = album;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getLengthInSeconds() {
        return lengthInSeconds;
    }

    public void setLengthInSeconds(int lengthInSeconds) {
        this.lengthInSeconds = lengthInSeconds;
    }

    public AlbumInfo getAlbum() {
        return album;
    }

    public void setAlbum(AlbumInfo album) {
        this.album = album;
    }

    public void setId(long l) {
        this.id = l;
    }
}
