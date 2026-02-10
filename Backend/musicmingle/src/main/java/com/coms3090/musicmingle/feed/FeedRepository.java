package com.coms3090.musicmingle.feed;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedRepository extends JpaRepository<Feed, Long> {
    public Feed findByUserUsername(String username);
    public boolean existsByUserUsername(String username);
}
