package com.coms3090.musicmingle;


import com.coms3090.musicmingle.feed.Feed;
import com.coms3090.musicmingle.lists.AttributedContainer;
import com.coms3090.musicmingle.lists.UserList;
import com.coms3090.musicmingle.recommendations.Recommendation;
import com.coms3090.musicmingle.reviews.Review;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Autowired;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
@JsonIdentityInfo(
        generator = ObjectIdGenerators.PropertyGenerator.class,
        property = "username"
)
@Entity
public class UserInfo {


    @Id
    private String username;
    private String password;
    private String email;

    //@ManyToMany(mappedBy = "following")
    //@ManyToMany

//    @ManyToMany(mappedBy = "following")
//    private Set<UserInfo> followers = new HashSet<UserInfo>();
//



    ////    @JoinTable(name="FollowRelations", joinColumns = {@JoinColumn(name="UserId")}, inverseJoinColumns = {@JoinColumn(name="ParentId")})
//    @JoinTable(name="follow_relations", joinColumns = {@JoinColumn(name="follower_id")}, inverseJoinColumns = {@JoinColumn(name="following_id")})
//    @ManyToMany
//    private Set<UserInfo> following = new HashSet<UserInfo>();



@OneToOne(mappedBy = "user")
private Recommendation recommendation;

@ManyToMany(mappedBy = "following")
private Set<UserInfo> followers = new HashSet<UserInfo>();

//    @JoinTable(name="FollowRelations", joinColumns = {@JoinColumn(name="UserId")}, inverseJoinColumns = {@JoinColumn(name="ParentId")})

@JoinTable(name="follow_relations", joinColumns = {@JoinColumn(name="follower_id")}, inverseJoinColumns = {@JoinColumn(name="following_id")})
@ManyToMany
private Set<UserInfo> following = new HashSet<UserInfo>();


//    @OneToMany(mappedBy = "following")
//    Set<FollowTransaction> following;
//
//    @OneToMany(mappedBy = "follower")
//    Set<FollowTransaction> followers;

    private Long recentReview; //stores the ID of the review, not the review itself.
    private String bio;
    private int followingCount;

    @OneToOne
    private Feed feed;

    @OneToMany(mappedBy = "user")
    private List<UserList> userLists;

    @OneToMany(mappedBy = "userInfo")
    private List<AttributedContainer> attributions;

    private List<Long> likedReviews;

    public UserInfo(){
        //bio = "";
        followingCount = 0;
        //following = new ArrayList<>();
        //recentReview = new Review();
    }

    // Constructor
    public UserInfo(String username, String password, String email) {
        this.username = username;
        this.password = password;
        this.email = email;
        //bio = "";
        followingCount = 0;
        likedReviews = new ArrayList<Long>();
        //recentReview = new Review();
    }

    public enum UserRole {
        USER,
        MODERATOR,
        ADMIN
    }

    @OneToMany(mappedBy = "user")
    private List<Review> reviews;

    // Getters and Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<Review> getReviews() {
        return reviews;
    }


    public int getFollowingCount(){ return followingCount; }

    public void initializeFollowingCount(){followingCount = 0;}

    public Set<UserInfo> getFollowers(){ return followers; }
    public Set<UserInfo> getFollowing(){ return following; }

    public String getBio(){ return bio; }

    public void setBio(String bio){ this.bio = bio; }

    public Long getRecentReview(){ return recentReview; }

    public void setRecentReview(Long recentReview){this.recentReview = recentReview;}

    public List<Long> getLikedReviews(){
        return likedReviews;
    }

    public void setLikedReviews(List<Long> likedReviews){
        this.likedReviews = likedReviews;
    }
    public boolean isFollowing(UserInfo user){
        return following.contains(user);
    }

    public Recommendation getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(Recommendation recommendation) {
        this.recommendation = recommendation;
    }
//    public void setFollowing(Set<FollowTransaction> followingList){
//        this.following = followingList;
//    }
//
//    public Set<FollowTransaction> getFollowers(){
//        return followers;
//    }


   // public void follow(UserInfo user){
//        if(followingList == null){
//            instantiateFollowingList();
//        }
//        FollowTransaction ft = new FollowTransaction(user, this);
//        if(FollowTransactionRepository.findByFollowerAndFollowing(user, this)){
//            FollowTransactionRepository.save(ft);
//            followingCount++;
//            //user.getFollowers().add();
//        }
//    }

//     public void follow(UserInfo user){
//
//        if(!following.contains(user)){
//            following.add(user);
//            followingCount++;
//            //user.getFollowers().add();
//        }
//    }


//
//    public void unfollow(UserInfo user){
////        if(followingList == null){
////            instantiateFollowingList();
////        }
//        FollowTransaction ft = new FollowTransaction(user, this);
//        if(following.contains(ft)){
//            following.remove(ft);
//            followingCount--;
//            //user.getFollowers().remove(this);
//        }
//    }
//
//    public int getId(){ return id; }
//
//    public void setId(int id){ this.id = id; }

    @Enumerated(EnumType.STRING)
    private UserRole role = UserRole.USER;  // Default role

    // Getter and setter
    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    // Method to check if user has moderator or admin privileges
    public boolean hasModeratorPrivileges() {
        return role == UserRole.MODERATOR || role == UserRole.ADMIN;
    }

    public boolean hasAdminPrivileges() {
        return role == UserRole.ADMIN;
    }
}