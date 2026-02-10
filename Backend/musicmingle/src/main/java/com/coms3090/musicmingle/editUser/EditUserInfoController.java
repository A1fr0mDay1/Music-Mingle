package com.coms3090.musicmingle.editUser;

import com.coms3090.musicmingle.UserInfo;
import com.coms3090.musicmingle.Signups.UserInfoRepository;
import com.coms3090.musicmingle.reviews.Review;
import com.coms3090.musicmingle.reviews.ReviewRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class EditUserInfoController {

    @Autowired
    private UserInfoRepository userInfoRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Operation(summary = "Add user information", description = "Creates a new user profile with the provided information.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User information saved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid user information")
    })
    @PostMapping("/add")
    public String addUserInfo(
            @RequestBody(description = "User information details")
            @org.springframework.web.bind.annotation.RequestBody UserInfo userInfo) {
        userInfoRepository.save(userInfo);
        return "User information saved successfully";
    }

    @Operation(summary = "Find user by username", description = "Retrieves user information for a specific username.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/{username}/findUsername")
    public UserInfo getUserInfo(
            @Parameter(description = "Username to search for")
            @PathVariable String username) {
        return userInfoRepository.findById(username).orElse(null);
    }

    @Operation(summary = "Update user information", description = "Updates all information for an existing user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User information updated successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PutMapping("/{username}")
    public String updateUserInfo(
            @Parameter(description = "Username of the user to update")
            @PathVariable String username,
            @RequestBody(description = "New user information")
            @org.springframework.web.bind.annotation.RequestBody UserInfo newUserInfo) {
        if (userInfoRepository.existsById(username)) {
            userInfoRepository.save(newUserInfo);
            return "User information updated successfully";
        } else {
            return "User not found";
        }
    }

    @Operation(summary = "Update username", description = "Changes the username for an existing user and updates associated data.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Username updated successfully"),
            @ApiResponse(responseCode = "400", description = "New username already taken"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PutMapping("/{username}/updateUsername")
    public String updateUsername(
            @Parameter(description = "Current username")
            @PathVariable String username,
            @Parameter(description = "New username")
            @RequestParam String newUsername) {
        UserInfo oldUserInfo = userInfoRepository.findById(username).orElse(null);
        if (oldUserInfo != null) {
            // First, check if the new username already exists
            if (userInfoRepository.existsById(newUsername)) {
                return "Username already taken";
            }

            // Create new user with the updated username
            UserInfo newUserInfo = new UserInfo();
            newUserInfo.setUsername(newUsername);
            newUserInfo.setEmail(oldUserInfo.getEmail());
            newUserInfo.setPassword(oldUserInfo.getPassword());
            userInfoRepository.save(newUserInfo);

            // Get all reviews associated with the old user
            List<Review> userReviews = reviewRepository.findByUserUsername(username);
            if (userReviews != null && !userReviews.isEmpty()) {
                // Update each review to reference the new user
                for (Review review : userReviews) {
                    review.setUser(newUserInfo);
                    reviewRepository.save(review);
                }
            }

            // Now it's safe to delete the old user
            userInfoRepository.delete(oldUserInfo);
            return "User username updated successfully";
        } else {
            return "User not found";
        }
    }

    @Operation(summary = "Update email address", description = "Updates the email address for an existing user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Email updated successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PutMapping("/{username}/updateEmail")
    public String updateUserEmail(
            @Parameter(description = "Username")
            @PathVariable String username,
            @Parameter(description = "New email address")
            @RequestParam String newEmail) {
        UserInfo userInfo = userInfoRepository.findById(username).orElse(null);
        if (userInfo != null) {
            userInfo.setEmail(newEmail);
            userInfoRepository.save(userInfo);
            return "User email updated successfully";
        } else {
            return "User not found";
        }
    }

    @Operation(summary = "Update password", description = "Updates the password for an existing user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Password updated successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PutMapping("/{username}/updatePassword")
    public String updateUserPassword(
            @Parameter(description = "Username")
            @PathVariable String username,
            @Parameter(description = "New password")
            @RequestParam String newPassword) {
        UserInfo userInfo = userInfoRepository.findById(username).orElse(null);
        if (userInfo != null) {
            userInfo.setPassword(newPassword);
            userInfoRepository.save(userInfo);
            return "User password updated successfully";
        } else {
            return "User not found";
        }
    }
}