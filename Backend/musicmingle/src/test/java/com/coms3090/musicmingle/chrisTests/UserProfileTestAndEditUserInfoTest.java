
package com.coms3090.musicmingle.chrisTests;

import com.coms3090.musicmingle.UserInfo;
import com.coms3090.musicmingle.editUser.EditUserInfoController;
import com.coms3090.musicmingle.editUser.SingleStringRequest;
import com.coms3090.musicmingle.editUser.UserProfileController;
import com.coms3090.musicmingle.reviews.Review;
import com.coms3090.musicmingle.reviews.ReviewRepository;
import com.coms3090.musicmingle.Signups.UserInfoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserProfileTestAndEditUserInfoTest  {

    @InjectMocks
    private UserProfileController userProfileController;

    @InjectMocks
    private EditUserInfoController editUserInfoController;

    @Mock
    private UserInfoRepository userInfoRepository;

    @Mock
    private ReviewRepository reviewRepository;

    private UserInfo user;
    private UserInfo anotherUser;
    private Review review;

    @BeforeEach
    public void setup() {
        user = new UserInfo("user1", "pass", "user1@example.com");
        anotherUser = new UserInfo("user2", "pass", "user2@example.com");

        review = new Review();
        review.setId(10L);

        user.setRecentReview(10L);
    }

    // ---------------------------- UserProfileController Tests ----------------------------

    @Test
    public void testFollowUserSuccess() {
        when(userInfoRepository.existsByUsername("user1")).thenReturn(true);
        when(userInfoRepository.existsByUsername("user2")).thenReturn(true);
        when(userInfoRepository.findByUsername("user1")).thenReturn(user);
        when(userInfoRepository.findByUsername("user2")).thenReturn(anotherUser);

        String result = userProfileController.followUser("user1", "user2");

        assertTrue(user.getFollowing().contains(anotherUser));
        assertTrue(anotherUser.getFollowers().contains(user));
        assertEquals("User user2 followed", result);
    }

    @Test
    public void testFollowUserFailsWhenFollowerDoesNotExist() {
        when(userInfoRepository.existsByUsername("user1")).thenReturn(false);

        String result = userProfileController.followUser("user1", "user2");

        assertEquals("Error: user user1 does not exist", result);
    }

    @Test
    public void testUnfollowUserSuccess() {
        user.getFollowing().add(anotherUser);
        anotherUser.getFollowers().add(user);

        when(userInfoRepository.existsByUsername("user1")).thenReturn(true);
        when(userInfoRepository.existsByUsername("user2")).thenReturn(true);
        when(userInfoRepository.findByUsername("user1")).thenReturn(user);
        when(userInfoRepository.findByUsername("user2")).thenReturn(anotherUser);

        String result = userProfileController.unfollowUser("user1", "user2");

        assertFalse(user.getFollowing().contains(anotherUser));
        assertFalse(anotherUser.getFollowers().contains(user));
        assertEquals("User user2 unfollowed", result);
    }

    @Test
    public void testUpdateUserBioSuccess() {
        when(userInfoRepository.existsByUsername("user1")).thenReturn(true);
        when(userInfoRepository.findByUsername("user1")).thenReturn(user);

        SingleStringRequest req = new SingleStringRequest();
        req.setRequest("New bio here");

        String result = userProfileController.updateUserBio("user1", req);

        assertEquals("New bio here", user.getBio());
        assertEquals("Bio updated to New bio here", result);
    }

    @Test
    public void testGetUserByUsernameSuccess() {
        when(userInfoRepository.existsByUsername("user1")).thenReturn(true);
        when(userInfoRepository.findByUsername("user1")).thenReturn(user);

        UserInfo result = userProfileController.getUserByUsername("user1");

        assertEquals("user1", result.getUsername());
    }

    @Test
    public void testGetMostRecentReviewSuccess() {
        when(userInfoRepository.existsByUsername("user1")).thenReturn(true);
        when(userInfoRepository.findByUsername("user1")).thenReturn(user);
        when(reviewRepository.existsByReviewId(10L)).thenReturn(true);
        when(reviewRepository.findByReviewId(10L)).thenReturn(review);

        Review result = userProfileController.getMostRecentReview("user1");

        assertEquals(10L, result.getId());
    }

    // ---------------------------- EditUserInfoController Tests ----------------------------

    @Test
    public void testAddUserInfo() {
        String result = editUserInfoController.addUserInfo(user);
        verify(userInfoRepository, times(1)).save(user);
        assertEquals("User information saved successfully", result);
    }

    @Test
    public void testGetUserInfoByUsername() {
        when(userInfoRepository.findById("user1")).thenReturn(Optional.of(user));
        UserInfo result = editUserInfoController.getUserInfo("user1");
        assertEquals("user1", result.getUsername());
    }

    @Test
    public void testUpdateUserInfoSuccess() {
        when(userInfoRepository.existsById("user1")).thenReturn(true);
        String result = editUserInfoController.updateUserInfo("user1", user);
        verify(userInfoRepository).save(user);
        assertEquals("User information updated successfully", result);
    }

    @Test
    public void testUpdateUsernameSuccess() {
        when(userInfoRepository.findById("user1")).thenReturn(Optional.of(user));
        when(userInfoRepository.existsById("newuser")).thenReturn(false);
        when(reviewRepository.findByUserUsername("user1")).thenReturn(List.of(review));

        String result = editUserInfoController.updateUsername("user1", "newuser");

        assertEquals("User username updated successfully", result);
        verify(userInfoRepository).save(any(UserInfo.class));
        verify(userInfoRepository).delete(user);
        verify(reviewRepository).save(review);
    }

    @Test
    public void testUpdateUsernameAlreadyTaken() {
        when(userInfoRepository.findById("user1")).thenReturn(Optional.of(user));
        when(userInfoRepository.existsById("newuser")).thenReturn(true);

        String result = editUserInfoController.updateUsername("user1", "newuser");

        assertEquals("Username already taken", result);
    }

    @Test
    public void testUpdateEmailSuccess() {
        when(userInfoRepository.findById("user1")).thenReturn(Optional.of(user));
        String result = editUserInfoController.updateUserEmail("user1", "new@example.com");
        assertEquals("new@example.com", user.getEmail());
        assertEquals("User email updated successfully", result);
    }

    @Test
    public void testUpdatePasswordSuccess() {
        when(userInfoRepository.findById("user1")).thenReturn(Optional.of(user));
        String result = editUserInfoController.updateUserPassword("user1", "newpass");
        assertEquals("newpass", user.getPassword());
        assertEquals("User password updated successfully", result);
    }

    @Test
    public void testUpdateUserInfoNotFound() {
        when(userInfoRepository.existsById("user1")).thenReturn(false);
        String result = editUserInfoController.updateUserInfo("user1", user);
        assertEquals("User not found", result);
    }
}

