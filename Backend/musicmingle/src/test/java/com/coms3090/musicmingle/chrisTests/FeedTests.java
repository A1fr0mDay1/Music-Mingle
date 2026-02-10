package com.coms3090.musicmingle.chrisTests;

import com.coms3090.musicmingle.UserInfo;
import com.coms3090.musicmingle.feed.Feed;
import com.coms3090.musicmingle.feed.FeedController;
import com.coms3090.musicmingle.feed.FeedRepository;
import com.coms3090.musicmingle.reviews.Review;
import com.coms3090.musicmingle.Signups.UserInfoRepository;
import com.coms3090.musicmingle.reviews.ReviewRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Sort;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FeedTests {

    @InjectMocks
    private FeedController feedController;

    @Mock
    private FeedRepository feedRepository;

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private UserInfoRepository userInfoRepository;

    private UserInfo testUser;
    private Feed testFeed;
    private List<Review> allReviews;
    private UserInfo followedUser;
    private UserInfo unfollowedUser;

    @BeforeEach
    public void setup() {
        testUser = new UserInfo("user1", "pass", "user1@email.com");
        followedUser = new UserInfo("followed", "pass", "followed@email.com");
        unfollowedUser = new UserInfo("notfollowed", "pass", "notfollowed@email.com");

        testUser.getFollowing().add(followedUser);

        Review review1 = new Review();
        review1.setId(1L);
        review1.setUser(followedUser);

        Review review2 = new Review();
        review2.setId(2L);
        review2.setUser(unfollowedUser);

        allReviews = Arrays.asList(review1, review2);

        testFeed = new Feed(testUser);
    }

    @Test
    public void testGrabFeed_UserExists_FeedExists() {
        when(userInfoRepository.existsByUsername("user1")).thenReturn(true);
        when(feedRepository.existsByUserUsername("user1")).thenReturn(true);
        when(feedRepository.findByUserUsername("user1")).thenReturn(testFeed);
        when(userInfoRepository.findByUsername("user1")).thenReturn(testUser);
        when(userInfoRepository.findByUsername("followed")).thenReturn(followedUser);
        when(userInfoRepository.findByUsername("notfollowed")).thenReturn(unfollowedUser);
        when(reviewRepository.findAll(Sort.by(Sort.Direction.DESC, "reviewId"))).thenReturn(allReviews);

        Feed result = feedController.grabFeed("user1");

        assertNotNull(result);
        assertEquals(testUser, result.getUser());
        assertEquals(2, result.getReviewList().size()); // Followed + extra filler
        verify(feedRepository).save(result);
    }

    @Test
    public void testGrabFeed_UserExists_FeedDoesNotExist() {
        when(userInfoRepository.existsByUsername("user1")).thenReturn(true);
        when(feedRepository.existsByUserUsername("user1")).thenReturn(false);
        when(userInfoRepository.findByUsername("user1")).thenReturn(testUser);
        when(userInfoRepository.findByUsername("followed")).thenReturn(followedUser);
        when(userInfoRepository.findByUsername("notfollowed")).thenReturn(unfollowedUser);
        when(reviewRepository.findAll(Sort.by(Sort.Direction.DESC, "reviewId"))).thenReturn(allReviews);

        Feed result = feedController.grabFeed("user1");

        assertNotNull(result);
        assertEquals(testUser, result.getUser());
        assertEquals(2, result.getReviewList().size());
        verify(feedRepository).save(result);
    }

    @Test
    public void testGrabFeed_UserDoesNotExist() {
        when(userInfoRepository.existsByUsername("user1")).thenReturn(false);

        Feed result = feedController.grabFeed("user1");

        assertNotNull(result);
        assertNull(result.getUser()); // Because it returns a new Feed()
        assertNull(result.getReviewList());
    }
}
