package com.coms3090.musicmingle.chrisTests;

import com.coms3090.musicmingle.UserInfo;
import com.coms3090.musicmingle.login.LoginController;
import com.coms3090.musicmingle.Signups.UserInfoRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class LoginTest {

    @InjectMocks
    private LoginController loginController;

    @Mock
    private UserInfoRepository userInfoRepository;

    private UserInfo validUser;

    @BeforeEach
    public void setup() {
        validUser = new UserInfo("testuser", "securePass", "test@example.com");
    }

    @Test
    public void testLoginGet_Success() {
        when(userInfoRepository.findByUsername("testuser")).thenReturn(validUser);

        String result = loginController.loginGet("testuser", "securePass");

        assertEquals("Login successful", result);
    }

    @Test
    public void testLoginGet_Failure_InvalidPassword() {
        when(userInfoRepository.findByUsername("testuser")).thenReturn(validUser);

        String result = loginController.loginGet("testuser", "wrongPass");

        assertEquals("Login failed", result);
    }

    @Test
    public void testLoginGet_Failure_UserNotFound() {
        when(userInfoRepository.findByUsername("unknown")).thenReturn(null);

        String result = loginController.loginGet("unknown", "anyPass");

        assertEquals("Login failed", result);
    }

    @Test
    public void testLoginPost_Success() {
        when(userInfoRepository.findByUsername("testuser")).thenReturn(validUser);

        String result = loginController.loginPost("testuser", "securePass");

        assertEquals("Login successful", result);
    }

    @Test
    public void testLoginPost_Failure_InvalidPassword() {
        when(userInfoRepository.findByUsername("testuser")).thenReturn(validUser);

        String result = loginController.loginPost("testuser", "badPass");

        assertEquals("Login failed", result);
    }

    @Test
    public void testLoginPost_Failure_UserNotFound() {
        when(userInfoRepository.findByUsername("ghost")).thenReturn(null);

        String result = loginController.loginPost("ghost", "ghostpass");

        assertEquals("Login failed", result);
    }
}
