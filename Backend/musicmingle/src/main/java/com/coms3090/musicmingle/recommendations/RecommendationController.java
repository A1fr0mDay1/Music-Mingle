package com.coms3090.musicmingle.recommendations;

import com.coms3090.musicmingle.Signups.UserInfoRepository;
import com.coms3090.musicmingle.UserInfo;
import com.coms3090.musicmingle.albums.AlbumInfo;
import com.coms3090.musicmingle.albums.AlbumRepository;
import com.coms3090.musicmingle.reviews.Review;
import com.coms3090.musicmingle.reviews.ReviewRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.transaction.Transactional;
import org.hibernate.dialect.unique.AlterTableUniqueDelegate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

@RestController
public class RecommendationController {

    @Autowired
    private RecommendationRepository recommendationRepository;

    @Autowired
    private UserInfoRepository userInfoRepository;

    @Autowired
    private AlbumRepository albumRepository;

    @Autowired
    private ReviewRepository reviewRepository;


    @Operation(summary = "Get a user's recommendations", description = "Generates a recommendation list.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully created recommendations"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/recommendations")
    //@PutMapping("/recommendations")
    public List<AlbumInfo> getRecommendations(@RequestParam String username){
        Recommendation newRec;
        ArrayList<AlbumInfo> temp;
        if(!userInfoRepository.existsByUsername(username)){ return null; }
        if(recommendationRepository.existsByUserUsername(username)){
                newRec = recommendationRepository.findByUserUsername(username);
        }
        else{
            newRec = new Recommendation();
            newRec.setUser(userInfoRepository.findByUsername(username));
        }
        temp = (ArrayList<AlbumInfo>) albumRepository.findAll();
        int index = 0;
        //loop to trim albums the user has already reviewed
        while(index < temp.size()){

            if(reviewRepository.existsByUserUsernameAndAlbumId(username, temp.get(index).getId())){

                temp.remove(index);
            }
            else{
                index++;
            }
        }
        index = 0;
        int index2 = 0;
        ArrayList<AlbumInfo> temp2 = new ArrayList<AlbumInfo>();
        //prioritize albums that their friends have liked
        boolean flag;
        while(index < temp.size()){
            flag = false;
            AlbumInfo select = temp.get(index);
            Iterator<UserInfo> userInfoIterator = userInfoRepository.findByUsername(username).getFollowers().iterator();
            while(userInfoIterator.hasNext()){
                Iterator<Review> reviewIterator = reviewRepository.findByUserUsername(userInfoIterator.next().getUsername()).iterator();
                while(reviewIterator.hasNext()){
                    if(reviewIterator.next().getAlbum().equals(select)){
                        temp2.add(select);
                        index2++;
                        temp.remove(index);
                        flag = true;
                    }
                }
            }
            if (!flag){
                index++;
            }
        }
        while(!temp.isEmpty()){
            temp2.add(temp.get(0));
            temp.remove(0);
        }
        newRec.setRecList(temp2);
        newRec.setDate(new Date());
        recommendationRepository.save(newRec);
        return temp2;
    }
    @Operation(summary = "Get a user's recommendations by genre", description = "Generates a list by a specified genre.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully created recommendations"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/recommendations/byGenre")
    //@PutMapping("/recommendations/byGenre")
    public List<AlbumInfo> getRecommendationsByGenre(@RequestParam String username, @RequestParam String genre){
        Recommendation newRec;
        ArrayList<AlbumInfo> temp;
        if(!userInfoRepository.existsByUsername(username) || albumRepository.findByGenre(genre).isEmpty()){ return null; }
        if(recommendationRepository.existsByUserUsername(username)){
            newRec = recommendationRepository.findByUserUsername(username);
        }
        else{
            newRec = new Recommendation();
            newRec.setUser(userInfoRepository.findByUsername(username));
        }
        temp = (ArrayList<AlbumInfo>) albumRepository.findByGenre(genre);
        int index = 0;
        //loop to trim albums the user has already reviewed
        while(index < temp.size()){

            if(reviewRepository.existsByUserUsernameAndAlbumId(username, temp.get(index).getId())){

                temp.remove(index);
            }
            else{
                index++;
            }
        }
        index = 0;
        int index2 = 0;
        ArrayList<AlbumInfo> temp2 = new ArrayList<AlbumInfo>();
        //prioritize albums that their friends have liked
        boolean flag;
        while(index < temp.size()){
            flag = false;
            AlbumInfo select = temp.get(index);
            Iterator<UserInfo> userInfoIterator = userInfoRepository.findByUsername(username).getFollowers().iterator();
            while(userInfoIterator.hasNext()){
                Iterator<Review> reviewIterator = reviewRepository.findByUserUsername(userInfoIterator.next().getUsername()).iterator();
                while(reviewIterator.hasNext()){
                    if(reviewIterator.next().getAlbum().equals(select)){
                        temp2.add(select);
                        index2++;
                        temp.remove(index);
                        flag = true;
                    }
                }
            }
            if (!flag){
                index++;
            }
        }
        while(!temp.isEmpty()){
            temp2.add(temp.get(0));
            temp.remove(0);
        }
        newRec.setRecList(temp2);
        newRec.setDate(new Date());
        recommendationRepository.save(newRec);
        return temp2;
    }






    //wholly unnecessary
    @Operation(summary = "Clear a user's recommendations", description = "Clears out the list from a user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully removed recommendations"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @Transactional
    @DeleteMapping("/recommendations")
    public String removeRecommendation(@RequestParam String username){
        if(!recommendationRepository.existsByUserUsername(username)){
            return "Error: User does not have an active recommendation!";
        }
        recommendationRepository.deleteByUserUsername(username);
        return "Recommendation removed";
    }



}
