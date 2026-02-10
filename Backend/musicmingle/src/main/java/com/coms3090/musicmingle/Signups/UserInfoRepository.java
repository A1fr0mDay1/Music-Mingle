package com.coms3090.musicmingle.Signups;

import org.springframework.data.jpa.repository.JpaRepository;
import com.coms3090.musicmingle.*;
import org.springframework.transaction.annotation.Transactional;

public interface UserInfoRepository extends JpaRepository<UserInfo, String> {

    UserInfo findByUsername(String username);

    @Transactional
    void deleteByUsername(String username);

    boolean existsByUsername(String username);
}
