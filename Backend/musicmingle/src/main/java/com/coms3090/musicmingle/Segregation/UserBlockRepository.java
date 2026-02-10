// UserBlockRepository.java
package com.coms3090.musicmingle.Segregation;

import com.coms3090.musicmingle.UserInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserBlockRepository extends JpaRepository<UserBlock, Long> {
    List<UserBlock> findByBlocker(UserInfo blocker);
    List<UserBlock> findByBlocked(UserInfo blocked);
    UserBlock findByBlockerAndBlocked(UserInfo blocker, UserInfo blocked);
    boolean existsByBlockerAndBlocked(UserInfo blocker, UserInfo blocked);
    void deleteByBlockerAndBlocked(UserInfo blocker, UserInfo blocked);
}