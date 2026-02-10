package com.coms3090.musicmingle.reviews;

import com.coms3090.musicmingle.albums.AlbumInfo;

public class ReviewRequestWithObjects {
    private Float rating;
    private String review;
    private String username;
    private AlbumInfo album;

    public Float getRating() {
        return rating;
    }

    public void setRating(Float rating) {
        this.rating = rating;
    }

    public String getReview() {
        return review;
    }

    public void setReview(String review) {
        this.review = review;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public AlbumInfo getAlbum() {
        return album;
    }

    public void setAlbum(AlbumInfo album) {
        this.album = album;
    }



}
