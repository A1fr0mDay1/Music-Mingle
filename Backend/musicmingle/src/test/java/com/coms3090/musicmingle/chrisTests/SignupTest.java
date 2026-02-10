package com.coms3090.musicmingle.chrisTests;

import com.coms3090.musicmingle.Signups.SignupController;
import com.coms3090.musicmingle.Signups.UserInfoRepository;
import com.coms3090.musicmingle.UserInfo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class SignupTest {

    @InjectMocks
    private SignupController signupController;

    @Mock
    private UserInfoRepository userInfoRepository;

    private UserInfo testUser;

    @BeforeEach
    public void setup() {
        testUser = new UserInfo("newUser", "securePassword", "new@example.com");
    }


    @Test
    public void testCreateUserSuccess() {
        when(userInfoRepository.findByUsername("newUser")).thenReturn(testUser);

        UserInfo result = signupController.createUser(testUser);

        assertNotNull(result);
        assertEquals("newUser", result.getUsername());
        verify(userInfoRepository).save(testUser);
        verify(userInfoRepository).findByUsername("newUser");
    }

    @Test
    public void testCreateUserNullRequest() {
        UserInfo result = signupController.createUser(null);

        assertNull(result);
        verify(userInfoRepository, never()).save(any());
    }

    @Test
    public void testDeleteUserSuccess() {
        when(userInfoRepository.existsByUsername("newUser")).thenReturn(true);

        String result = signupController.deleteUser("newUser");

        assertEquals("User newUser deleted", result);
        verify(userInfoRepository).deleteByUsername("newUser");
    }

    @Test
    public void testDeleteUserNotFound() {
        when(userInfoRepository.existsByUsername("ghost")).thenReturn(false);

        String result = signupController.deleteUser("ghost");

        assertEquals("ERROR: User ghost not found", result);
        verify(userInfoRepository, never()).deleteByUsername("ghost");
    }
}
