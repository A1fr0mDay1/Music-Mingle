package com.coms3090.musicmingle.login;

import com.coms3090.musicmingle.UserInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/login")
public class LoginController {

    @Autowired
    private com.coms3090.musicmingle.Signups.UserInfoRepository userInfoRepository;

    @Operation(summary = "Login using GET", description = "Authenticate a user by providing username and password via GET request.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "401", description = "Login failed")
    })
    @GetMapping
    public String loginGet(@RequestParam String username, @RequestParam String password) {
        UserInfo user = userInfoRepository.findByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            return "Login successful";
        } else {
            return "Login failed";
        }
    }

    @Operation(summary = "Login using POST", description = "Authenticate a user by providing username and password via POST request.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "401", description = "Login failed")
    })
    @PostMapping
    public String loginPost(@RequestParam String username, @RequestParam String password) {
        UserInfo user = userInfoRepository.findByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            return "Login successful";
        } else {
            return "Login failed";
        }
    }
}