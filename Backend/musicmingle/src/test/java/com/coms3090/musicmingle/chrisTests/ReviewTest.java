package com.coms3090.musicmingle.chrisTests;

import com.coms3090.musicmingle.Signups.UserInfoRepository;
import com.coms3090.musicmingle.UserInfo;
import com.coms3090.musicmingle.albums.AlbumInfo;
import com.coms3090.musicmingle.albums.AlbumRepository;
import com.coms3090.musicmingle.albums.trackList.Song;
import com.coms3090.musicmingle.lists.AttributedContainer;
import com.coms3090.musicmingle.reviews.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.w3c.dom.Attr;

import javax.swing.text.html.Option;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReviewTest {

    @InjectMocks
    private ReviewController reviewController;

    @Mock
    private AlbumRepository albumRepository;

    @Mock
    private UserInfoRepository userInfoRepository;

    @Mock
    private ReviewRepository reviewRepository;

    private AlbumInfo testAlbum;

    private Review testReview;

    private UserInfo testUser;




    @BeforeEach
    public void setup(){
        testReview = new Review();
        testUser = new UserInfo();
        testAlbum = new AlbumInfo();
        testUser.setUsername("testuser");
        testUser.setPassword("xyz");
        testUser.setEmail("abc@x.yz");
        testAlbum.setArtist("Artist");
        testAlbum.setGenre("Genre");
        testAlbum.setReleaseYear(1234);
        testAlbum.setId(1L);
        testReview.setUser(testUser);
        testReview.setAlbum(testAlbum);
        testReview.setRating((float)4.5);
        testReview.setReview("Review");
        testReview.setId(1L);
    }

    @Test
    public void testCreateReview(){
        when(reviewRepository.findByUserUsernameAndAlbum(testUser.getUsername(), testAlbum)).thenReturn(null);
        when(albumRepository.findByTitleAndArtistAndReleaseYear(testReview.getAlbum().getTitle(), testReview.getAlbum().getArtist(), testReview.getAlbum().getReleaseYear())).thenReturn(Optional.ofNullable(testAlbum));
        when(userInfoRepository.existsByUsername(testReview.getUsername())).thenReturn(true);
        when(userInfoRepository.findByUsername(testUser.getUsername())).thenReturn(testUser);
        when(reviewRepository.findByUserUsernameAndAlbum(testUser.getUsername(), testAlbum)).thenReturn(testReview);
       // when(albumRepository.findById((any()).getAlbum().getId())).thenReturn(Optional.ofNullable(testAlbum));
        when(reviewRepository.save(any(Review.class))).thenReturn(testReview);
        ReviewRequest rr = new ReviewRequest();
        rr.setReview(testReview.getReview());
        rr.setAlbumArtist(testAlbum.getArtist());
        rr.setUsername(testReview.getUsername());
        rr.setAlbumTitle(testAlbum.getTitle());
        rr.setAlbumYear(testAlbum.getReleaseYear());
        rr.setRating(testReview.getRating());
        ReviewResponse response = reviewController.addReview(rr);
        assertEquals(testReview, response.getReview());
        assertEquals("success", response.getStatus());

    }
    @Test
    public void testCreateReviewWithObject(){
        when(reviewRepository.findByUserUsernameAndAlbum(testUser.getUsername(), testAlbum)).thenReturn(null);
        //when(albumRepository.findByTitleAndArtistAndReleaseYear(testReview.getAlbum().getTitle(), testReview.getAlbum().getArtist(), testReview.getAlbum().getReleaseYear())).thenReturn(Optional.ofNullable(testAlbum));
        when(albumRepository.existsById(1L)).thenReturn(true);
        when(userInfoRepository.existsByUsername(testReview.getUsername())).thenReturn(true);
        when(userInfoRepository.findByUsername(testUser.getUsername())).thenReturn(testUser);
        when(reviewRepository.findByUserUsernameAndAlbum(testUser.getUsername(), testAlbum)).thenReturn(testReview);
        ReviewRequestWithObjects rr = new ReviewRequestWithObjects();
        rr.setReview(testReview.getReview());
        rr.setAlbum(testAlbum);
        rr.setUsername(testReview.getUsername());
        rr.setRating(testReview.getRating());
        when(reviewRepository.save(any(Review.class))).thenReturn(testReview);
        ReviewResponse response = reviewController.addReviewWithObject(rr);
        assertEquals(testReview, response.getReview());
        assertEquals("success", response.getStatus());
    }

    @Test
    public void testGetReviewById(){
        when(reviewRepository.existsByReviewId(1L)).thenReturn(true);
        when(reviewRepository.findByReviewId(1L)).thenReturn(testReview);
        Review returnReview = reviewController.getReviewById(1L);
        assertEquals(testReview, returnReview);
    }

    @Test
    public void testGetReviewByAlbumJSON(){
        when(reviewRepository.existsByAlbumId(testAlbum.getId())).thenReturn(true);
        ArrayList<Review> al = new ArrayList<>();
        al.add(testReview);
        when(reviewRepository.findByAlbumId(testAlbum.getId())).thenReturn(al);
        List<Review> list = reviewController.getReviewByAlbumJSON(testAlbum);
        assertEquals(al.get(0), list.get(0));
        when(reviewRepository.existsByAlbumId(testAlbum.getId())).thenReturn(false);
        list = reviewController.getReviewByAlbumJSON(testAlbum);
        assertEquals(list, null);
    }

    @Test
    public void testGetReviewsByUser(){
        ArrayList<Review> al = new ArrayList<>();
        al.add(testReview);
        when(reviewRepository.findByUserUsername(testUser.getUsername())).thenReturn(al);
        List<Review> list = reviewController.getReviewsByUser(testUser.getUsername());
        assertEquals(al.get(0),list.get(0));
    }

    @Test
    public void testGetReviewsByAlbum(){
        ArrayList<Review> al = new ArrayList<>();
        al.add(testReview);
        when(reviewRepository.findByAlbumId(1L)).thenReturn(al);
        List<Review> list = reviewController.getReviewsByAlbum(testAlbum.getId());
        assertEquals(al.get(0),list.get(0));
    }

    @Test
    public void testUpdateReviewSuccess() {
        ReviewRequestWithObjects rr = new ReviewRequestWithObjects();
        rr.setUsername(testUser.getUsername());
        rr.setReview("Updated Review");
        rr.setRating(4.0f);

        when(reviewRepository.existsByReviewId(testReview.getId())).thenReturn(true);
        when(userInfoRepository.existsByUsername(testUser.getUsername())).thenReturn(true);
        when(userInfoRepository.findByUsername(testUser.getUsername())).thenReturn(testUser);
        when(reviewRepository.findByReviewId(testReview.getId())).thenReturn(testReview);
        when(reviewRepository.save(any(Review.class))).thenReturn(testReview);

        ReviewResponse response = reviewController.updateReview(testReview.getId(), rr);

        assertEquals("success", response.getStatus());
        assertEquals("Review " + testReview.getId() + " edited", response.getMessage());
        assertNotNull(response.getReview());
    }

    @Test
    public void testUpdateReviewReviewNotExist() {
        ReviewRequestWithObjects rr = new ReviewRequestWithObjects();
        rr.setUsername(testUser.getUsername());

        when(reviewRepository.existsByReviewId(testReview.getId())).thenReturn(false);

        ReviewResponse response = reviewController.updateReview(testReview.getId(), rr);

        assertEquals("failure", response.getStatus());
        assertEquals("Error: review does not exist", response.getMessage());
        assertNull(response.getReview());
    }

    @Test
    public void testUpdateReviewUserNotExist() {
        ReviewRequestWithObjects rr = new ReviewRequestWithObjects();
        rr.setUsername("nonexistent");

        when(reviewRepository.existsByReviewId(testReview.getId())).thenReturn(true);
        when(userInfoRepository.existsByUsername("nonexistent")).thenReturn(false);

        ReviewResponse response = reviewController.updateReview(testReview.getId(), rr);

        assertEquals("failure", response.getStatus());
        assertEquals("Error: user does not exist", response.getMessage());
    }

    @Test
    public void testDeleteReviewExists() {
        when(reviewRepository.existsById(testReview.getId())).thenReturn(true);
        reviewController.deleteReview(testReview.getId());
        verify(reviewRepository).deleteById(testReview.getId());
    }

    @Test
    public void testDeleteReviewDoesNotExist() {
        when(reviewRepository.existsById(testReview.getId())).thenReturn(false);
        reviewController.deleteReview(testReview.getId());
        verify(reviewRepository, never()).deleteById(any());
    }

    @Test
    public void testDeleteReviewByUserAndAlbumExists() {
        when(reviewRepository.existsByUserUsernameAndAlbumId(testUser.getUsername(), testAlbum.getId())).thenReturn(true);
        reviewController.deleteReviewParam(testUser.getUsername(), testAlbum.getId());
        verify(reviewRepository).deleteByUserUsernameAndAlbumId(testUser.getUsername(), testAlbum.getId());
    }

    @Test
    public void testDeleteReviewByUserAndAlbumNotExists() {
        when(reviewRepository.existsByUserUsernameAndAlbumId(testUser.getUsername(), testAlbum.getId())).thenReturn(false);
        reviewController.deleteReviewParam(testUser.getUsername(), testAlbum.getId());
        verify(reviewRepository, never()).deleteByUserUsernameAndAlbumId(any(), any());
    }

    @Test
    public void testLikeReviewSuccess() {
        testUser.setLikedReviews(new ArrayList<>());

        when(userInfoRepository.existsByUsername(testUser.getUsername())).thenReturn(true);
        when(reviewRepository.existsById(testReview.getId())).thenReturn(true);
        when(userInfoRepository.findByUsername(testUser.getUsername())).thenReturn(testUser);
        when(reviewRepository.findByReviewId(testReview.getId())).thenReturn(testReview);

        String result = reviewController.likeReview(testUser.getUsername(), testReview);

        assertEquals("Review " + testReview.getId() + " liked", result);
        verify(userInfoRepository).save(testUser);
        verify(reviewRepository).save(testReview);
    }

    @Test
    public void testLikeReviewAlreadyLiked() {
        testUser.setLikedReviews(new ArrayList<>(List.of(testReview.getId())));

        when(userInfoRepository.existsByUsername(testUser.getUsername())).thenReturn(true);
        when(reviewRepository.existsById(testReview.getId())).thenReturn(true);
        when(userInfoRepository.findByUsername(testUser.getUsername())).thenReturn(testUser);

        String result = reviewController.likeReview(testUser.getUsername(), testReview);
        assertEquals("Error: user already liked review", result);
    }

    @Test
    public void testUnlikeReviewSuccess() {
        testUser.setLikedReviews(new ArrayList<>(List.of(testReview.getId())));

        when(userInfoRepository.existsByUsername(testUser.getUsername())).thenReturn(true);
        when(reviewRepository.existsById(testReview.getId())).thenReturn(true);
        when(userInfoRepository.findByUsername(testUser.getUsername())).thenReturn(testUser);
        when(reviewRepository.findByReviewId(testReview.getId())).thenReturn(testReview);

        String result = reviewController.unlikeReview(testUser.getUsername(), testReview);
        assertEquals("Review " + testReview.getId() + " unliked", result);
        verify(userInfoRepository).save(testUser);
        verify(reviewRepository).save(testReview);
    }

    @Test
    public void testUnlikeReviewNotLiked() {
        testUser.setLikedReviews(new ArrayList<>()); // empty list

        when(userInfoRepository.existsByUsername(testUser.getUsername())).thenReturn(true);
        when(reviewRepository.existsById(testReview.getId())).thenReturn(true);
        when(userInfoRepository.findByUsername(testUser.getUsername())).thenReturn(testUser);

        String result = reviewController.unlikeReview(testUser.getUsername(), testReview);
        assertEquals("Error: user has not liked review", result);
    }








}
