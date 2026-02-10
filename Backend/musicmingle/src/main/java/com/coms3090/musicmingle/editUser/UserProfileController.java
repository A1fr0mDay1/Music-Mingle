package com.coms3090.musicmingle.editUser;

import com.coms3090.musicmingle.Signups.UserInfoRepository;
import com.coms3090.musicmingle.UserInfo;
import com.coms3090.musicmingle.reviews.Review;
import com.coms3090.musicmingle.reviews.ReviewRepository;
import com.coms3090.musicmingle.reviews.ReviewResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashSet;

@RestController
public class UserProfileController {
    @Autowired
    UserInfoRepository userInfoRepository;

//    @Autowired
//    FollowTransactionRepository followTransactionRepository;

    @Autowired
    ReviewRepository reviewRepository;

    @Operation(summary = "Follow a user", description = "Adds one user to another user's following list, and vice versa on the followed list.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Request went through, but no guarantee on whether a follow was successful"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/follow")
    public String followUser(@Parameter(description = "User that is following") @RequestParam String username, @Parameter(description = "User to be followed") @RequestParam String toFollow){

        if(userInfoRepository.existsByUsername(username)){
//            if(userInfoRepository.findByUsername(username).getSelf() == null){
//                userInfoRepository.findByUsername(username).instantiateSelf();
//            }
//            if(userInfoRepository.findByUsername(username).getFollowing() == null){
//                userInfoRepository.findByUsername(username).setFollowing(new HashSet<>());
//            }
            if(userInfoRepository.existsByUsername(toFollow)){
//                FollowTransaction ft = new FollowTransaction(userInfoRepository.findByUsername(username), userInfoRepository.findByUsername(toFollow));
//                if(followTransactionRepository.findByFollowerAndFollowing(userInfoRepository.findByUsername(username), userInfoRepository.findByUsername(toFollow)) == null){
//                    followTransactionRepository.save(ft);
//                    //user.getFollowers().add();
//                }
                //userInfoRepository.findByUsername(username).follow(userInfoRepository.findByUsername(toFollow));
                UserInfo follower = userInfoRepository.findByUsername(username);
                UserInfo following = userInfoRepository.findByUsername(toFollow);
                follower.getFollowing().add(following);
                following.getFollowers().add(follower);
                userInfoRepository.save(follower);
                userInfoRepository.save(following);
                return "User " + toFollow + " followed";
            }
            else
                return "Error: user " + toFollow + " does not exist";

        }
        else
            return "Error: user " + username + " does not exist";
    }

    @Operation(summary = "Unfollow a user", description = "Removes one user from another user's following list, and vice versa on the followed list.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Request went through, but no guarantee on whether an unfollow was successful"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping("/follow")
    public String unfollowUser(@Parameter(description = "User that is following") @RequestParam String username, @Parameter(description = "User to be unfollowed") @RequestParam String toFollow){
        if(userInfoRepository.existsByUsername(username)){

            if(userInfoRepository.existsByUsername(toFollow)){
                UserInfo follower = userInfoRepository.findByUsername(username);
                UserInfo following = userInfoRepository.findByUsername(toFollow);
                follower.getFollowing().remove(following);
                following.getFollowers().remove(follower);
                userInfoRepository.save(follower);
                userInfoRepository.save(following);
                return "User " + toFollow + " unfollowed";
            }
            else
                return "Error: user " + toFollow + " does not exist";

        }
        else
            return "Error: user " + username + " does not exist";
    }

    @Operation(summary = "Set a bio", description = "Sets the bio of the given user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Bio of user set"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/users/{username}/bio")
    public String updateUserBio(@Parameter(description = "Username") @PathVariable String username, @Parameter(description = "New user bio") @RequestBody SingleStringRequest newBio){
        if(userInfoRepository.existsByUsername(username)){

            UserInfo updatedUser = userInfoRepository.findByUsername(username);
            updatedUser.setBio(newBio.getRequest());
            userInfoRepository.save(updatedUser);
            return "Bio updated to " + userInfoRepository.findByUsername(username).getBio();
        }
        else{
            return "Error: user not found";
        }
    }


    @Operation(summary = "Get a user", description = "Returns the UserInfo object of one user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User info grabbed"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/users/{username}")
    public UserInfo getUserByUsername(@Parameter(description = "Username") @PathVariable String username){
        if(userInfoRepository.existsByUsername(username)){
            return userInfoRepository.findByUsername(username);
        }
        else return new UserInfo();
    }


    @Operation(summary = "Get a user's most recent review", description = "Checks if the user exists, then finds and returns their most recent review.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Review grabbed"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/users/{username}/mostrecent")
    public Review getMostRecentReview(@Parameter(description = "Username") @PathVariable String username){
        if(userInfoRepository.existsByUsername(username)){
            if(reviewRepository.existsByReviewId(userInfoRepository.findByUsername(username).getRecentReview())){
                return reviewRepository.findByReviewId(userInfoRepository.findByUsername(username).getRecentReview());
            }
            else return new Review();
        }
        else return new Review();
    }
}
