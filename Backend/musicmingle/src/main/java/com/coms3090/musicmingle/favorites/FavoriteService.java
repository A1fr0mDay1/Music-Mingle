package com.coms3090.musicmingle.favorites;

import com.coms3090.musicmingle.DeezerApi.DeezerApiClient;
import com.coms3090.musicmingle.DeezerApi.DeezerTrack;
import com.coms3090.musicmingle.favorites.Favorite;
import com.coms3090.musicmingle.favorites.FavoriteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final DeezerApiClient deezerApiClient;

    @Autowired
    public FavoriteService(FavoriteRepository favoriteRepository, DeezerApiClient deezerApiClient) {
        this.favoriteRepository = favoriteRepository;
        this.deezerApiClient = deezerApiClient;
    }

    /**
     * Get all favorites for a user
     */
    public List<Favorite> getUserFavorites(String userId) {
        return favoriteRepository.findByUserId(userId);
    }

    /**
     * Check if a track is in user's favorites
     */
    public boolean isTrackFavorited(String userId, String trackId) {
        return favoriteRepository.existsByUserIdAndTrackId(userId, trackId);
    }

    /**
     * Add a track to favorites
     */
    @Transactional
    public Favorite addToFavorites(String userId, String trackId) throws IOException {
        // Check if already in favorites
        if (isTrackFavorited(userId, trackId)) {
            Optional<Favorite> existingFavorite = favoriteRepository.findByUserIdAndTrackId(userId, trackId);
            return existingFavorite.orElse(null);
        }

        // Get track details from Deezer
        DeezerTrack track = deezerApiClient.getTrack(trackId);

        // Create new favorite
        Favorite favorite = new Favorite(
                userId,
                track.getId(),
                track.getTitle(),
                track.getArtist(),
                track.getAlbumCover(),
                track.getPreviewUrl(),
                LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        );

        // Save to database
        return favoriteRepository.save(favorite);
    }

    /**
     * Remove a track from favorites
     */
    @Transactional
    public void removeFromFavorites(String userId, String trackId) {
        favoriteRepository.deleteByUserIdAndTrackId(userId, trackId);
    }

    /**
     * Get a specific favorite
     */
    public Optional<Favorite> getFavorite(String userId, String trackId) {
        return favoriteRepository.findByUserIdAndTrackId(userId, trackId);
    }

    /**
     * Update favorite details (for example, if track metadata changes)
     */
    @Transactional
    public Favorite updateFavorite(Long id, Favorite updatedFavorite) {
        Optional<Favorite> favorite = favoriteRepository.findById(id);

        if (favorite.isPresent()) {
            Favorite existingFavorite = favorite.get();

            // Update fields if provided
            if (updatedFavorite.getTitle() != null) {
                existingFavorite.setTitle(updatedFavorite.getTitle());
            }
            if (updatedFavorite.getArtist() != null) {
                existingFavorite.setArtist(updatedFavorite.getArtist());
            }
            if (updatedFavorite.getAlbumCover() != null) {
                existingFavorite.setAlbumCover(updatedFavorite.getAlbumCover());
            }
            if (updatedFavorite.getPreviewUrl() != null) {
                existingFavorite.setPreviewUrl(updatedFavorite.getPreviewUrl());
            }

            return favoriteRepository.save(existingFavorite);
        }

        return null;
    }

    /**
     * Delete a favorite by ID
     */
    @Transactional
    public void deleteFavorite(Long id) {
        favoriteRepository.deleteById(id);
    }
}