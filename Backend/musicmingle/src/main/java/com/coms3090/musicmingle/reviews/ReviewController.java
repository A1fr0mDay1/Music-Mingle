package com.coms3090.musicmingle.reviews;

import com.coms3090.musicmingle.UserInfo;
import com.coms3090.musicmingle.albums.AlbumInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
public class ReviewController {

    @Autowired
    com.coms3090.musicmingle.reviews.ReviewRepository reviewRepository;
    @Autowired
    com.coms3090.musicmingle.albums.AlbumRepository albumRepository;
    @Autowired
    com.coms3090.musicmingle.Signups.UserInfoRepository userInfoRepository;


    @Operation(summary = "Add a review sans Album object", description = "Adds a new review from a user to the review database. This method does not use an Album object in its request.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully added review"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/reviews")
    public ReviewResponse addReview(@Parameter(description = "Review, not using an album object") @RequestBody ReviewRequest reviewBody){
        ReviewResponse response = new ReviewResponse();
        response.setReview(null);
        if(reviewBody == null){
            response.setMessage("Error: review not provided");
            response.setStatus("failure");
            return response;
        }
        if(albumRepository.findByTitleAndArtistAndReleaseYear(reviewBody.getAlbumTitle(), reviewBody.getAlbumArtist(), reviewBody.getAlbumYear()).stream().findFirst().orElse(null) == null){
            response.setMessage("Error: album does not exist");
            response.setStatus("failure");
            return response;
        }
        if(!userInfoRepository.existsByUsername(reviewBody.getUsername())){
            response.setMessage("Error: user does not exist");
            response.setStatus("failure");
            return response;
        }
        Review review = new Review();
        review.setUser(userInfoRepository.findByUsername(reviewBody.getUsername()));
        review.setAlbum(albumRepository.findByTitleAndArtistAndReleaseYear(reviewBody.getAlbumTitle(), reviewBody.getAlbumArtist(), reviewBody.getAlbumYear()).stream().findFirst().orElse(null));
        review.setRating(reviewBody.getRating());
        review.setReview(reviewBody.getReview());
        reviewRepository.save(review);
        UserInfo updatedUser = userInfoRepository.findByUsername(review.getUsername());
        updatedUser.setRecentReview(reviewRepository.findByUserUsernameAndAlbum(updatedUser.getUsername(), review.getAlbum()).getId());
        userInfoRepository.save(updatedUser);
        response.setMessage("Review by " + review.getUsername() + " created with id " + review.getId());
        response.setStatus("success");
        response.setReview(reviewRepository.findByUserUsernameAndAlbum(reviewBody.getUsername(), albumRepository.findByTitleAndArtistAndReleaseYear(reviewBody.getAlbumTitle(), reviewBody.getAlbumArtist(), reviewBody.getAlbumYear()).stream().findFirst().orElse(null)));
        return response;
    }


    @Operation(summary = "Add a review with Album object", description = "Adds a new review from a user to the review database. This method does use an Album object in its request.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully added review"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/reviews/object")
    public ReviewResponse addReviewWithObject(@Parameter(description = "Review, using an album object") @RequestBody ReviewRequestWithObjects reviewBody){
        ReviewResponse response = new ReviewResponse();
        response.setReview(null);
        if(reviewBody == null){
            response.setMessage("Error: review not provided");
            response.setStatus("failure");
            return response;
        }
        if(!albumRepository.existsById(reviewBody.getAlbum().getId())){
            response.setMessage("Error: album does not exist");
            response.setStatus("failure");
            return response;
        }
        if(!userInfoRepository.existsByUsername(reviewBody.getUsername())){
            response.setMessage("Error: user does not exist");
            response.setStatus("failure");
            return response;
        }
        if(reviewRepository.existsByUserUsernameAndAlbumId(reviewBody.getUsername(), reviewBody.getAlbum().getId())){
            response.setMessage("Error: user " + reviewBody.getUsername() + " already has review for " + reviewBody.getAlbum().getTitle());
            response.setStatus("failure");
            return response;
        }
        Review review = new Review();
        review.setUser(userInfoRepository.findByUsername(reviewBody.getUsername()));
        review.setAlbum(reviewBody.getAlbum());
        review.setRating(reviewBody.getRating());
        review.setReview(reviewBody.getReview());
        //review.getAlbum().setTrackList(albumRepository.findById(review.getAlbum().getId()).get().getTrackList());
        reviewRepository.save(review);
        UserInfo updatedUser = userInfoRepository.findByUsername(review.getUsername());
        updatedUser.setRecentReview(reviewRepository.findByUserUsernameAndAlbum(updatedUser.getUsername(), review.getAlbum()).getId());
        userInfoRepository.save(updatedUser);
        //userInfoRepository.findByUsername(review.getUsername()).setRecentReview(reviewRepository.findByUserUsernameAndAlbum(review.getUsername(), review.getAlbum()).getId());
        response.setMessage("Review by " + review.getUsername() + " created with id " + review.getId());
        response.setStatus("success");
        response.setReview(reviewRepository.findByUserUsernameAndAlbum(reviewBody.getUsername(), reviewBody.getAlbum()));
        return response;
    }

    @Operation(summary = "Grab a review via ID", description = "Queries the review database with the given ID and returns the resulting review.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully found review"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/reviews/{id}")
    public Review getReviewById(@Parameter(description = "Review ID") @PathVariable Long id){
        if(reviewRepository.existsByReviewId(id)){
            return reviewRepository.findByReviewId(id);
        }
        else return null;
    }

    @Operation(summary = "Grab an album's reviews", description = "Queries the review database for reviews associated with the given album and returns a List of the result. This method does this with an Album object in the request.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully found reviews"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/reviews")
    public List<Review> getReviewByAlbumJSON(@Parameter(description = "Album object") @RequestBody AlbumInfo album){
        if(reviewRepository.existsByAlbumId(album.getId())){
            return reviewRepository.findByAlbumId(album.getId());
        }
        else return null;
    }

    @Operation(summary = "Grab all of a user's reviews", description = "Queries the review database with the given user and returns the resulting reviews in a List.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully found review"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/user/{username}/reviews")
    public List<Review> getReviewsByUser(@Parameter(description = "Username") @PathVariable String username){
        return reviewRepository.findByUserUsername(username);
    }

    @Operation(summary = "Grab an album's reviews", description = "Queries the review database for reviews associated with the given album and returns a List of the result. This method does this with an album's ID in the request.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully found reviews"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/albums/{id}/reviews")
    public List<Review> getReviewsByAlbum(@Parameter(description = "Album ID") @PathVariable Long id){
        return reviewRepository.findByAlbumId(id);
    }


    @Operation(summary = "Edit a review", description = "Changes the review specified by ID with the contents in the review request.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully edited the review"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/reviews/{id}")
    public ReviewResponse updateReview(@Parameter(description = "Review ID") @PathVariable Long id, @Parameter(description = "New review, using Album object") @RequestBody ReviewRequestWithObjects review){
        ReviewResponse response = new ReviewResponse();
        response.setReview(null);
        if(!reviewRepository.existsByReviewId(id)){
            response.setMessage("Error: review does not exist");
            response.setStatus("failure");
            return response;
        }
        Review updatedReview = new Review();
        //so technically the code in here is all bad practice BUT we did check if the review existed above so it's probably chill
        if(review.getUsername() != null && userInfoRepository.existsByUsername(review.getUsername())) {
            updatedReview.setUser(userInfoRepository.existsByUsername(review.getUsername()) ? userInfoRepository.findByUsername(review.getUsername()) : userInfoRepository.findByUsername(reviewRepository.findByReviewId(id).getUsername()));
            updatedReview.setReview(review.getReview() != null ? review.getReview() : reviewRepository.findByReviewId(id).getReview());
            updatedReview.setRating(review.getRating() != null ? review.getRating() : reviewRepository.findByReviewId(id).getRating());
            updatedReview.setAlbum(reviewRepository.findByReviewId(id).getAlbum());
            updatedReview.setId(id);
            reviewRepository.save(updatedReview);
            response.setStatus("success");
            response.setMessage("Review " + id + " edited");
            response.setReview(reviewRepository.findByReviewId(id));
        }
        else {
            response.setMessage("Error: user does not exist");
            response.setStatus("failure");
            return response;
        }
        return response;
    }

    @Operation(summary = "Delete a review by review ID", description = "Checks if the review exists and deletes it if it does.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully deleted review"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping("/reviews/delete")
    public void deleteReview(@Parameter(description = "Review ID") @RequestParam Long id){
        if(reviewRepository.existsById(id)){
            reviewRepository.deleteById(id);
        }
    }

    @Operation(summary = "Delete a review by username and album ID", description = "Checks if the review exists and deletes it if it does. It performs this query using a username and album ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully deleted review"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping("/users/{username}/reviews/delete")
    public void deleteReviewParam(@Parameter(description = "Username") @PathVariable String username, @Parameter(description = "Album ID") @RequestParam Long id){
        if(reviewRepository.existsByUserUsernameAndAlbumId(username, id)){
            reviewRepository.deleteByUserUsernameAndAlbumId(username, id);
        }
    }

    @Operation(summary = "Like a review", description = "Adds a review to a user's liked reviews list if it is not liked already.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Request went through, but no guarantee of a successful like"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/users/{username}/reviews/like")
    public String likeReview(@Parameter(description = "Username") @PathVariable String username, @Parameter(description = "Review") @RequestBody Review review){
        if(userInfoRepository.existsByUsername(username) && reviewRepository.existsById(review.getId())){
            UserInfo ui = userInfoRepository.findByUsername(username);
            ui.setLikedReviews(ui.getLikedReviews() == null ? new ArrayList<Long>() : ui.getLikedReviews());
            if(!ui.getLikedReviews().contains(review.getId())){
                ui.getLikedReviews().add(review.getId());
                userInfoRepository.save(ui);
                Review temp = reviewRepository.findByReviewId(review.getId());
                temp.incrementLikeCount();
                reviewRepository.save(temp);
                return "Review " + review.getId() + " liked";
            }
            return "Error: user already liked review";
        }
        return "Error: user or review not found";
    }

    @Operation(summary = "Unlike a review", description = "Removes a review to a user's liked reviews list if it is liked already.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Request went through, but no guarantee of a successful unlike"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping("/users/{username}/reviews/like")
    public String unlikeReview(@Parameter(description = "Username") @PathVariable String username, @Parameter(description = "Review") @RequestBody Review review){
        if(userInfoRepository.existsByUsername(username) && reviewRepository.existsById(review.getId())){
            UserInfo ui = userInfoRepository.findByUsername(username);
            ui.setLikedReviews(ui.getLikedReviews() == null ? new ArrayList<Long>() : ui.getLikedReviews());
            if(ui.getLikedReviews().contains(review.getId())){
                ui.getLikedReviews().remove(review.getId());
                userInfoRepository.save(ui);
                Review temp = reviewRepository.findByReviewId(review.getId());
                temp.decrementLikeCount();
                reviewRepository.save(temp);
                return "Review " + review.getId() + " unliked";
            }
            return "Error: user has not liked review";
        }
        return "Error: user or review not found";
    }

}
