//package com.coms3090.musicmingle.editUser;
//
//import com.coms3090.musicmingle.UserInfo;
//import jakarta.persistence.Entity;
//import jakarta.persistence.Id;
//import jakarta.persistence.JoinColumn;
//import jakarta.persistence.ManyToOne;
//
//@Entity
//public class FollowTransaction {
//
//    @Id
//    Long transaction_id;
//
//    public FollowTransaction(UserInfo follower, UserInfo following){
//        this.follower = follower;
//        this.following = following;
//    }
//    @ManyToOne
//    @JoinColumn(name = "follower_id")
//    private UserInfo follower;
//
//    @ManyToOne
//    @JoinColumn(name = "following_id")
//    private UserInfo following;
//
//
//    public UserInfo getFollower() {
//        return follower;
//    }
//
//    public void setFollower(UserInfo follower) {
//        this.follower = follower;
//    }
//
//    public UserInfo getFollowing() {
//        return following;
//    }
//
//    public void setFollowing(UserInfo following) {
//        this.following = following;
//    }
//
//
//
//
//}
