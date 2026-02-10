package com.coms3090.musicmingle.discussion;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ForumThreadRepository extends JpaRepository<ForumThread, Long> {
    List<ForumThread> findByCategoryId(Long categoryId);
}