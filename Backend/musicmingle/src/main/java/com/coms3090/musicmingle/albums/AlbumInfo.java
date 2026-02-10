package com.coms3090.musicmingle.albums;

import com.coms3090.musicmingle.albums.trackList.Song;
import com.coms3090.musicmingle.lists.AttributedContainer;
import com.coms3090.musicmingle.recommendations.Recommendation;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.util.List;

@Entity
public class AlbumInfo {



    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String artist;
    private String genre;
    private int releaseYear;



    @ManyToMany
    private List<Recommendation> inRecs;

    @OneToMany(mappedBy = "album", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Song> trackList;
    
    private int trackCount;

    @OneToMany(mappedBy = "albumInfo")
    private List<AttributedContainer> attributions;

    public void addSong(Song song) {
        trackList.add(song);
        song.setAlbum(this);
    }

    public AlbumInfo() {}

    public Long getId() {
        return id;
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

    public int getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(int releaseYear) {
        this.releaseYear = releaseYear;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public List<Song> getTrackList() {
        return trackList;
    }

    public void increaseTrackCount() {
        trackCount++;
    }

    public void setTrackList(List<Song> trackList) {
        this.trackList = trackList;
    }

    public int getTrackCount() {
        return trackCount;
    }

    public void setTrackCount(int trackCount) {
        this.trackCount = trackCount;
    }

    public List<Recommendation> getInRecs() {
        return inRecs;
    }

    public void setInRecs(List<Recommendation> inRecs) {
        this.inRecs = inRecs;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
