package com.coms3090.musicmingle.feed;

import com.coms3090.musicmingle.Signups.UserInfoRepository;
import com.coms3090.musicmingle.reviews.Review;
import com.coms3090.musicmingle.reviews.ReviewRepository;
import com.coms3090.musicmingle.reviews.ReviewResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@RestController
public class FeedController {

    @Autowired
    private FeedRepository feedRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private UserInfoRepository userInfoRepository;


    @Operation(summary = "Grab a user's feed", description = "Retrieve the updated feed of a specific user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved the user's feed"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/feed")
    public Feed grabFeed(@Parameter(description = "Username") @RequestParam String username){
        if(userInfoRepository.existsByUsername(username)){
            Feed retFeed = (feedRepository.existsByUserUsername(username)) ? feedRepository.findByUserUsername(username) : new Feed(userInfoRepository.findByUsername(username));
            List<Review> tempList = reviewRepository.findAll(Sort.by(Sort.Direction.DESC, "reviewId"));
            List<Review> builtList = new ArrayList<Review>();
            ;
            //int i = 0;
//            while(tempList.size() > 25){
//                if(!userInfoRepository.findByUsername(username).getFollowing().contains(userInfoRepository.findByUsername(tempList.get(i).getUsername())))
//                    tempList.remove(i);
//                else
//                    i++;
//            }
            for(int i = 0; i < tempList.size(); i++){
                if(userInfoRepository.findByUsername(username).getFollowing().contains(userInfoRepository.findByUsername(tempList.get(i).getUsername())))
                    builtList.add(tempList.get(i));
                else
                    i++;
            }
            int i = 0;
                while(builtList.size() < 25 && i < tempList.size()){
                    if(!userInfoRepository.findByUsername(username).getFollowing().contains(userInfoRepository.findByUsername(tempList.get(i).getUsername())))
                        builtList.add(tempList.get(i));
                    i++;
                }

            retFeed.generateFeed(builtList);
            feedRepository.save(retFeed);
            return retFeed;
        }
        return new Feed();
    }

}
