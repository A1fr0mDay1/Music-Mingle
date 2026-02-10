package com.coms3090.musicmingle.favorites;

import com.coms3090.musicmingle.favorites.Favorite;
import com.coms3090.musicmingle.favorites.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    @Autowired
    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    /**
     * Get all favorites for a user
     */
    @GetMapping("/{userId}")
    public ResponseEntity<List<Favorite>> getUserFavorites(@PathVariable String userId) {
        List<Favorite> favorites = favoriteService.getUserFavorites(userId);
        return ResponseEntity.ok(favorites);
    }

    /**
     * Check if a track is in user's favorites
     */
    @GetMapping("/{userId}/check/{trackId}")
    public ResponseEntity<Map<String, Boolean>> checkFavorite(
            @PathVariable String userId,
            @PathVariable String trackId) {
        boolean isFavorite = favoriteService.isTrackFavorited(userId, trackId);
        return ResponseEntity.ok(Map.of("isFavorite", isFavorite));
    }

    /**
     * Add a track to favorites
     */
    @PostMapping("/{userId}/add")
    public ResponseEntity<?> addToFavorites(
            @PathVariable String userId,
            @RequestBody Map<String, String> request) {

        String trackId = request.get("trackId");
        if (trackId == null) {
            return ResponseEntity
                    .badRequest()
                    .body(Map.of("error", "trackId is required"));
        }

        try {
            Favorite favorite = favoriteService.addToFavorites(userId, trackId);
            return ResponseEntity.status(HttpStatus.CREATED).body(favorite);
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Remove a track from favorites
     */
    @DeleteMapping("/{userId}/remove/{trackId}")
    public ResponseEntity<?> removeFromFavorites(
            @PathVariable String userId,
            @PathVariable String trackId) {

        try {
            favoriteService.removeFromFavorites(userId, trackId);
            return ResponseEntity.ok(Map.of("message", "Favorite removed successfully"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Get a specific favorite
     */
    @GetMapping("/{userId}/track/{trackId}")
    public ResponseEntity<?> getFavorite(
            @PathVariable String userId,
            @PathVariable String trackId) {

        Optional<Favorite> favorite = favoriteService.getFavorite(userId, trackId);
        return favorite
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Update a favorite
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateFavorite(
            @PathVariable Long id,
            @RequestBody Favorite updatedFavorite) {

        Favorite favorite = favoriteService.updateFavorite(id, updatedFavorite);
        if (favorite != null) {
            return ResponseEntity.ok(favorite);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * Delete a favorite by ID
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFavorite(@PathVariable Long id) {
        try {
            favoriteService.deleteFavorite(id);
            return ResponseEntity.ok(Map.of("message", "Favorite deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}