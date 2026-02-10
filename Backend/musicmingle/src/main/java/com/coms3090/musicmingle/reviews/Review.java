package com.coms3090.musicmingle.reviews;

import com.coms3090.musicmingle.UserInfo;
import com.coms3090.musicmingle.feed.Feed;
import com.coms3090.musicmingle.lists.AttributedContainer;
import jakarta.persistence.*;
import com.coms3090.musicmingle.albums.AlbumInfo;
import org.apache.catalina.User;
import org.hibernate.annotations.Cascade;

import java.util.List;
import java.util.Set;

@Entity
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reviewId;

    private Float rating;
    private String review;

    @ManyToOne
    @JoinColumn(name="album_id")
    private AlbumInfo album;

    @ManyToOne
    @JoinColumn(name="user_id")
    private UserInfo user;

    @ManyToMany(mappedBy = "reviews")
    private List<Feed> feeds;

    @OneToMany(mappedBy = "review")
    private List<AttributedContainer> attributions;

    private int likeCount;

    public Long getId() {
        return reviewId;
    }

    public void setId(Long id) {
        this.reviewId = id;
    }

    public AlbumInfo getAlbum() {
        return album;
    }

    public void setAlbum(AlbumInfo album) {
        this.album = album;
    }

    public String getReview() {
        return review;
    }

    public void setReview(String review) {
        this.review = review;
    }

    public Float getRating() {
        return rating;
    }

    public void setRating(Float rating) {
        this.rating = rating;
    }

    public String getUsername() {
        return user == null ? null : user.getUsername();
    }

    public void setUser(UserInfo user){
        this.user = user;
    }

    public void incrementLikeCount(){
        likeCount++;
    }

    public void decrementLikeCount(){
        if (likeCount > 0){
            likeCount--;
        }
    }
}
