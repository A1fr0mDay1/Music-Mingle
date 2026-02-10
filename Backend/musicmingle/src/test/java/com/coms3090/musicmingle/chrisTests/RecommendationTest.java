package com.coms3090.musicmingle.chrisTests;

import com.coms3090.musicmingle.UserInfo;
import com.coms3090.musicmingle.albums.AlbumInfo;
import com.coms3090.musicmingle.recommendations.Recommendation;
import com.coms3090.musicmingle.recommendations.RecommendationController;
import com.coms3090.musicmingle.recommendations.RecommendationRepository;
import com.coms3090.musicmingle.reviews.Review;
import com.coms3090.musicmingle.reviews.ReviewRepository;
import com.coms3090.musicmingle.Signups.UserInfoRepository;
import com.coms3090.musicmingle.albums.AlbumRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RecommendationTest {

    @InjectMocks
    private RecommendationController recommendationController;

    @Mock
    private RecommendationRepository recommendationRepository;

    @Mock
    private UserInfoRepository userInfoRepository;

    @Mock
    private AlbumRepository albumRepository;

    @Mock
    private ReviewRepository reviewRepository;

    private UserInfo testUser;
    private UserInfo follower;
    private AlbumInfo album1;
    private AlbumInfo album2;
    private Review followerReview;

    @BeforeEach
    public void setup() {
        testUser = new UserInfo("testuser", "pass", "test@example.com");
        follower = new UserInfo("follower", "pass", "follower@example.com");
        testUser.getFollowers().add(follower);

        album1 = new AlbumInfo();
        album1.setId(1L);

        album2 = new AlbumInfo();
        album2.setId(2L);

        followerReview = new Review();
        followerReview.setAlbum(album1);
    }

    @Test
    public void testGetRecommendations_NewRecommendationCreated() {
        when(userInfoRepository.existsByUsername("testuser")).thenReturn(true);
        when(recommendationRepository.existsByUserUsername("testuser")).thenReturn(false);
        when(userInfoRepository.findByUsername("testuser")).thenReturn(testUser);
        when(albumRepository.findAll()).thenReturn(new ArrayList<>(Arrays.asList(album1, album2)));
        when(reviewRepository.existsByUserUsernameAndAlbumId("testuser", 1L)).thenReturn(false);
        when(reviewRepository.existsByUserUsernameAndAlbumId("testuser", 2L)).thenReturn(false);
        when(reviewRepository.findByUserUsername("follower")).thenReturn(new ArrayList<>(List.of(followerReview)));

        List<AlbumInfo> result = recommendationController.getRecommendations("testuser");

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(album1, result.get(0)); // prioritized
        verify(recommendationRepository).save(any(Recommendation.class));
    }

    @Test
    public void testGetRecommendations_ExistingRecommendationUsed() {
        Recommendation existingRec = new Recommendation();
        existingRec.setUser(testUser);

        when(userInfoRepository.existsByUsername("testuser")).thenReturn(true);
        when(recommendationRepository.existsByUserUsername("testuser")).thenReturn(true);
        when(recommendationRepository.findByUserUsername("testuser")).thenReturn(existingRec);
        when(userInfoRepository.findByUsername("testuser")).thenReturn(testUser);
        when(albumRepository.findAll()).thenReturn(new ArrayList<>(Collections.singletonList(album1)));
        when(reviewRepository.existsByUserUsernameAndAlbumId("testuser", 1L)).thenReturn(false);
        when(reviewRepository.findByUserUsername("follower")).thenReturn(new ArrayList<>(List.of(followerReview)));

        List<AlbumInfo> result = recommendationController.getRecommendations("testuser");

        assertEquals(1, result.size());
        assertEquals(album1, result.get(0));
    }

    @Test
    public void testGetRecommendations_UserDoesNotExist() {
        when(userInfoRepository.existsByUsername("invalid")).thenReturn(false);

        List<AlbumInfo> result = recommendationController.getRecommendations("invalid");

        assertNull(result);
    }

    @Test
    public void testGetRecommendationsByGenre_Success() {
        when(userInfoRepository.existsByUsername("testuser")).thenReturn(true);
        when(albumRepository.findByGenre("rock")).thenReturn(new ArrayList<>(Arrays.asList(album1, album2)));
        when(userInfoRepository.findByUsername("testuser")).thenReturn(testUser);
        when(reviewRepository.existsByUserUsernameAndAlbumId("testuser", 1L)).thenReturn(false);
        when(reviewRepository.existsByUserUsernameAndAlbumId("testuser", 2L)).thenReturn(false);
        when(reviewRepository.findByUserUsername("follower")).thenReturn(new ArrayList<>(List.of(followerReview)));
        when(recommendationRepository.existsByUserUsername("testuser")).thenReturn(false);

        List<AlbumInfo> result = recommendationController.getRecommendationsByGenre("testuser", "rock");

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(album1, result.get(0));
        verify(recommendationRepository).save(any(Recommendation.class));
    }

    @Test
    public void testGetRecommendationsByGenre_InvalidUserOrGenre() {
        when(userInfoRepository.existsByUsername("testuser")).thenReturn(true);
        when(albumRepository.findByGenre("unknown")).thenReturn(new ArrayList<>());

        List<AlbumInfo> result = recommendationController.getRecommendationsByGenre("testuser", "unknown");

        assertNull(result);
    }

    @Test
    public void testRemoveRecommendation_Success() {
        when(recommendationRepository.existsByUserUsername("testuser")).thenReturn(true);

        String result = recommendationController.removeRecommendation("testuser");

        assertEquals("Recommendation removed", result);
        verify(recommendationRepository).deleteByUserUsername("testuser");
    }

    @Test
    public void testRemoveRecommendation_Failure() {
        when(recommendationRepository.existsByUserUsername("testuser")).thenReturn(false);

        String result = recommendationController.removeRecommendation("testuser");

        assertEquals("Error: User does not have an active recommendation!", result);
        verify(recommendationRepository, never()).deleteByUserUsername("testuser");
    }
}
