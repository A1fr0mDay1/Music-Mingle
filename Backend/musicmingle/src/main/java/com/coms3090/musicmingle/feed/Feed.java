package com.coms3090.musicmingle.feed;

import com.coms3090.musicmingle.UserInfo;
import com.coms3090.musicmingle.reviews.Review;
import com.coms3090.musicmingle.reviews.ReviewRepository;
import com.coms3090.musicmingle.reviews.ReviewResponse;
import jakarta.persistence.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;

import java.util.Date;
import java.util.List;
import java.util.Set;

@Entity
public class Feed {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

//    @Autowired
//    ReviewRepository reviewRepository;

    @OneToOne(mappedBy = "feed")
    private UserInfo user;

    @JoinTable(
            name = "feed_reviews",
            joinColumns = @JoinColumn(name = "feed_id"),
            inverseJoinColumns = @JoinColumn(name = "review_id")
    )
    @ManyToMany
    private List<Review> reviews;

    private Date lastGenerated;

    public Feed(){

    }

    public Feed(UserInfo user){
        this.user = user;
    }


    public List<Review> getReviewList() {
        return reviews;
    }

    public UserInfo getUser() {
        return user;
    }

    public void setUser(UserInfo user) {
        this.user = user;
    }

    public void generateFeed(List<Review> tempList){
        lastGenerated = new Date();

        //reviews.clear();
        //Set<Review> tempList = (Set<Review>) reviewRepository.findAll(Sort.by(Sort.Direction.ASC, "reviewId"));
//        while(tempList.size() > 25){
//
//            tempList.remove(0);
//        }
        reviews = tempList;
    }
    public void setFeed(List<Review> reviewList) {
        this.reviews = reviewList;
        lastGenerated = new Date();
    }
}
