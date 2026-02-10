package com.coms3090.musicmingle.Signups;

import com.coms3090.musicmingle.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
public class SignupController {

    @Autowired
    UserInfoRepository userRepository;

//    @PostMapping("/users")
//    String createUser(@RequestBody UserInfo user){
//        if (user == null){
//            return "Error: User not provided";
//        }
//        user.initializeFollowingCount();
//        userRepository.save(user);
//        return "User " + user.getUsername() + " created";
//    }

    @Operation(summary = "Creates a user", description = "Adds a user to the database and returns it to the client.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User created"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/users")
    @Transactional
    public UserInfo createUser(@Parameter(description = "User") @RequestBody UserInfo user) {
        if (user == null) {
            return null;
        }
        user.initializeFollowingCount();
        userRepository.save(user);
        return userRepository.findByUsername(user.getUsername());
    }


    @Operation(summary = "Deletes a user", description = "Removes a user from the database.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User deleted"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping("/users/{username}")
    public String deleteUser(@Parameter(description = "User") @PathVariable String username){
        if(userRepository.existsByUsername(username)) {
            userRepository.deleteByUsername(username);
            return "User " + username + " deleted";
        }
        else
            return "ERROR: User " + username + " not found";
    }



}

