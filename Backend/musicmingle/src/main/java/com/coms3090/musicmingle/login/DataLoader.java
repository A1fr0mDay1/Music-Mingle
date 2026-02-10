package com.coms3090.musicmingle.login;

import com.coms3090.musicmingle.UserInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import com.coms3090.musicmingle.Signups.UserInfoRepository;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private UserInfoRepository userInfoRepository;

    @Override
    public void run(String... args) throws Exception {
        // Add dummy users
        userInfoRepository.save(new UserInfo("user1", "password1", "user1@example.com"));
        userInfoRepository.save(new UserInfo("user2", "password2", "user2@example.com"));
        userInfoRepository.save(new UserInfo("user3", "password3", "user3@example.com"));

        if (!userInfoRepository.existsByUsername("admin")) {
            // Create admin user
            UserInfo admin = new UserInfo("admin", "adminpass", "admin@musicmingle.com");
            admin.setRole(UserInfo.UserRole.ADMIN);
            userInfoRepository.save(admin);
        }
    }
}