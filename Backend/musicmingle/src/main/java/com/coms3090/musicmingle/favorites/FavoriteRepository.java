package com.coms3090.musicmingle.favorites;

import com.coms3090.musicmingle.favorites.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    // Find all favorites for a specific user
    List<Favorite> findByUserId(String userId);

    // Find a specific favorite track for a user
    Optional<Favorite> findByUserIdAndTrackId(String userId, String trackId);

    // Delete a favorite by user ID and track ID
    void deleteByUserIdAndTrackId(String userId, String trackId);

    // Check if a track is already in favorites
    boolean existsByUserIdAndTrackId(String userId, String trackId);
}