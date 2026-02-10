package com.coms3090.musicmingle.lists;

import com.coms3090.musicmingle.Signups.UserInfoRepository;
import com.coms3090.musicmingle.albums.AlbumRepository;
import com.coms3090.musicmingle.albums.trackList.SongRepository;
import com.coms3090.musicmingle.reviews.ReviewRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.transaction.Transactional;
import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class UserListController {

    @Autowired
    private UserListRepository userListRepository;

    @Autowired
    private UserInfoRepository userInfoRepository;

    @Autowired
    private AttributedContainerRepository attributedContainerRepository;

    @Autowired
    private AlbumRepository albumRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private SongRepository songRepository;


    @Operation(summary = "Create a list", description = "Creates a list tied to the user. It initializes a Date created as well.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully created list"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/lists/create")
    public UserList createList(@RequestBody UserListRequest request){
        if(!userInfoRepository.existsByUsername(request.getUser().getUsername()) || userListRepository.existsByUserUsernameAndTitle(request.getUser().getUsername(), request.getTitle()))
            return null;
        UserList returnList = new UserList(request.getUser(), request.getTitle(), null, request.getDescription());
        userListRepository.save(returnList);
        return returnList;
    }

    @Operation(summary = "Get lists by username", description = "Queries the repository for all lists associated with a username.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully pulled lists"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/lists/{username}")
    public List<UserList> getAllListsOfUser(@PathVariable String username){
        return userListRepository.findByUserUsername(username);
    }

    @Operation(summary = "Get list by id", description = "Queries the repository for a list associated with that ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully pulled list"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/lists/id/{id}")
    public UserList getListViaID(@PathVariable Long id){
        if(userListRepository.existsById(id)){
            return userListRepository.findByListId(id);
        }
        return null;
    }

    @Operation(summary = "Update List details", description = "Can change the associated user, title, or description.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully edited list"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/lists/edit")
    public UserList editList(@RequestBody UserListRequest request, @RequestParam Long id){
        if(!userListRepository.existsByListId(id))
            return null;
        boolean isModified = false;
        UserList returnList = userListRepository.findByListId(id);
        if(request.getUser() != null && !returnList.getUser().getUsername().equals(request.getUser().getUsername())){
            isModified = true;
            returnList.setUser(request.getUser());
        }
        if(request.getDescription() != null && !returnList.getListDescription().equals(request.getDescription())){
            isModified = true;
            returnList.setListDescription(request.getDescription());
        }
        if(request.getTitle() != null && !returnList.getListTitle().equals(request.getTitle())){
            isModified = true;
            returnList.setListTitle(request.getTitle());
        }
        if(isModified)
            returnList.modify();
        userListRepository.save(returnList);
        return returnList;
    }

    @Operation(summary = "Add to list", description = "Adds an AttributedContainer to the UserList. The AttributedContainer can be four things: an Album, a Review, a User, or a Song. It also allows for the user to include an attribution as to why it's on the list.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully added to list"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/lists/add")
    public UserList addItem(@RequestBody AttributedContainer obj, @RequestParam Long id){
        if(!userListRepository.existsByListId(id))
            return null;
        UserList temp = userListRepository.findByListId(id);

        List<AttributedContainer> list = temp.getContents();
        switch(obj.getAttributionType()){
            case ALBUM:
                if(!albumRepository.existsById(obj.getAlbumInfo().getId())){
                    return null;
                }
                break;
            case SONG:
                if(!songRepository.existsById(obj.getSong().getId())){
                    return null;
                }
                break;
            case USER:
                if(!userInfoRepository.existsByUsername((obj.getUserInfo().getUsername()))){
                    return null;
                }
                break;
            case REVIEW:
                if(!reviewRepository.existsByReviewId(obj.getId())){
                    return null;
                }
        }
        attributedContainerRepository.save(obj);
        list.add(obj);
        System.out.println(list);
        temp.setContents(list);
        //System.out.println("[DEBUG] reassigned list - " + temp.getContents() +  " -> " + obj.getUserInfo().getUsername());
        temp.modify();
        userListRepository.save(temp);
        return userListRepository.findByListId(id);
    }

    @Operation(summary = "Swap out an element", description = "Exchange one AttributedContainer in the UserList with a new one.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully swapped"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PutMapping("/lists/changeAttribution")
    public UserList changeAttribution(@RequestBody ChangeAttributedContainerRequest request, @RequestParam Long id){
        if(!userListRepository.existsByListId(id))
            return null;
        UserList returnList = userListRepository.findByListId(id);
        List<AttributedContainer> list = returnList.getContents();
        boolean modified = false;
        for(int i = 0; i < list.size() || (modified); i++){
            if(list.get(i).equals(request.getOld())){
                AttributedContainer ac = attributedContainerRepository.findByAttributionId(list.get(i).getId());
                ac.replaceWith(request.getNewOne());
                attributedContainerRepository.save(ac);
                list.set(i, attributedContainerRepository.findByAttributionId(ac.getId()));

                modified = true;
            }
        }
        if(!modified){
            return null;
        }
        returnList.setContents(list);
        returnList.modify();
        userListRepository.save(returnList);
        return returnList;
    }

    @Operation(summary = "Remove element from list", description = "Removes an AttributedContainer from the UserList.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully removed element"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @Transactional
    @DeleteMapping("/lists/remove")
    public UserList removeItem(@RequestBody AttributedContainer obj, @RequestParam Long id){
        if(!userListRepository.existsByListId(id))
            return null;
        UserList returnList = userListRepository.findByListId(id);
        List<AttributedContainer> list = returnList.getContents();
        boolean flag = false;
        for(int i = 0; i < list.size() && !flag; i++){
            //System.out.println("[DEBUG] iteration " + i + " -> " + list.get(i).equals(obj));
            if(list.get(i).equals(obj)){
                attributedContainerRepository.deleteByAttributionId(list.get(i).getId());
                list.remove(i);
                flag = true;
            }
        }
        //System.out.println("flag = " + flag);
        returnList.setContents(list);
        returnList.modify();
        userListRepository.save(returnList);
        return returnList;
    }

    @Operation(summary = "Delete list", description = "Deletes a full list.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Deleted List"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @Transactional
    @DeleteMapping("/lists/delete")
    public String deleteList(@RequestParam Long id){
         if(!userListRepository.existsByListId(id))
            return "Error: List does not exist";
        List<AttributedContainer> list = userListRepository.findByListId(id).getContents();
        while(!list.isEmpty()){
            attributedContainerRepository.deleteByAttributionId(list.get(0).getId());
            list.remove(0);
        }
        userListRepository.deleteByListId(id);
        return "List deleted";
    }

//    @PutMapping("/lists")
//    public UserList editList(@RequestBody UserList neoList){
//
//        return new UserList();
//    }





}
