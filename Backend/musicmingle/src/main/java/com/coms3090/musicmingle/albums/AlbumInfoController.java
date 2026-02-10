package com.coms3090.musicmingle.albums;

import com.coms3090.musicmingle.albums.trackList.Song;
import com.coms3090.musicmingle.albums.trackList.SongRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.parameters.RequestBody;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/albumInfoes")
public class AlbumInfoController {
    @Autowired
    private AlbumRepository albumRepository;

    @Autowired
    private SongRepository songRepository;

    @Operation(summary = "Get all albums", description = "Retrieve a list of all albums.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved the list of albums"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping
    public List<AlbumInfo> getAllAlbums() {
        return albumRepository.findAll();
    }

    @Operation(summary = "Get album by ID", description = "Retrieve a specific album by its ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved the album"),
            @ApiResponse(responseCode = "404", description = "Album not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<AlbumInfo> getAlbumById(
            @Parameter(description = "Album ID") @PathVariable Long id) {
        Optional<AlbumInfo> album = albumRepository.findById(id);
        return album.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Create a new album", description = "Add a new album to the system.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Album successfully created"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    @PostMapping
    public ResponseEntity<AlbumInfo> createAlbum(
            @RequestBody(description = "Album information")
            @org.springframework.web.bind.annotation.RequestBody AlbumInfo albumInfo) {
        Optional<AlbumInfo> existingAlbum = albumRepository.findByTitleAndArtistAndReleaseYear(
                albumInfo.getTitle(),
                albumInfo.getArtist(),
                albumInfo.getReleaseYear()
        );

        if (existingAlbum.isPresent()) {
            return ResponseEntity.ok(existingAlbum.get());
        } else {
            if (albumInfo.getTrackList() != null) {
                for (Song track : albumInfo.getTrackList()) {
                    albumInfo.setTrackCount(0);
                    track.setAlbum(albumInfo);
                    albumInfo.increaseTrackCount();
                }
                albumInfo.setTrackCount(albumInfo.getTrackList().size());
            } else {
                albumInfo.setTrackCount(0);
            }

            AlbumInfo savedAlbum = albumRepository.save(albumInfo);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedAlbum);
        }
    }

    @Operation(summary = "Update an album", description = "Update the details of an existing album.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Album successfully updated"),
            @ApiResponse(responseCode = "404", description = "Album not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<AlbumInfo> updateAlbum(
            @Parameter(description = "Album ID") @PathVariable Long id,
            @RequestBody(description = "Updated album information")
            @org.springframework.web.bind.annotation.RequestBody AlbumInfo albumDetails) {
        Optional<AlbumInfo> album = albumRepository.findById(id);
        if (album.isPresent()) {
            AlbumInfo updatedAlbum = album.get();
            updatedAlbum.setTitle(albumDetails.getTitle());
            updatedAlbum.setArtist(albumDetails.getArtist());
            updatedAlbum.setReleaseYear(albumDetails.getReleaseYear());
            updatedAlbum.setGenre(albumDetails.getGenre());
            albumRepository.save(updatedAlbum);
            return ResponseEntity.ok(updatedAlbum);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Partially update an album", description = "Update specific fields of an existing album.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Album successfully updated"),
            @ApiResponse(responseCode = "404", description = "Album not found")
    })
    @PatchMapping("/{id}")
    public ResponseEntity<AlbumInfo> patchAlbum(
            @Parameter(description = "Album ID") @PathVariable Long id,
            @RequestBody(description = "Partial album information")
            @org.springframework.web.bind.annotation.RequestBody AlbumInfo albumDetails) {
        Optional<AlbumInfo> album = albumRepository.findById(id);
        if (album.isPresent()) {
            AlbumInfo updatedAlbum = album.get();

            if (albumDetails.getTitle() != null) {
                updatedAlbum.setTitle(albumDetails.getTitle());
            }

            if (albumDetails.getArtist() != null) {
                updatedAlbum.setArtist(albumDetails.getArtist());
            }

            if (albumDetails.getReleaseYear() != 0) {
                updatedAlbum.setReleaseYear(albumDetails.getReleaseYear());
            }

            if (albumDetails.getGenre() != null) {
                updatedAlbum.setGenre(albumDetails.getGenre());
            }

            albumRepository.save(updatedAlbum);
            return ResponseEntity.ok(updatedAlbum);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Delete an album", description = "Delete an album by its ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Album successfully deleted"),
            @ApiResponse(responseCode = "404", description = "Album not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAlbum(
            @Parameter(description = "Album ID") @PathVariable Long id) {
        Optional<AlbumInfo> album = albumRepository.findById(id);
        if (album.isPresent()) {
            for (Song song : album.get().getTrackList()) {
                songRepository.delete(song);
            }
            albumRepository.delete(album.get());
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Search controller methods

    @Operation(summary = "Find albums by artist", description = "Retrieve all albums by a specific artist.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved albums")
    })
    @GetMapping("/search/findByArtist")
    public List<AlbumInfo> findByArtist(
            @Parameter(description = "Artist name") @RequestParam String artist) {
        return albumRepository.findByArtist(artist);
    }

    @Operation(summary = "Find albums by genre", description = "Retrieve all albums of a specific genre.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved albums")
    })
    @GetMapping("/search/findByGenre")
    public List<AlbumInfo> findByGenre(
            @Parameter(description = "Genre") @RequestParam String genre) {
        return albumRepository.findByGenre(genre);
    }

    @Operation(summary = "Find albums by release year", description = "Retrieve all albums released in a specific year.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved albums")
    })
    @GetMapping("/search/findByReleaseYear")
    public List<AlbumInfo> findByReleaseYear(
            @Parameter(description = "Release year") @RequestParam int releaseYear) {
        return albumRepository.findByReleaseYear(releaseYear);
    }

    @Operation(summary = "Find albums by title", description = "Retrieve all albums with a specific title.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved albums")
    })
    @GetMapping("/search/findByTitle")
    public List<AlbumInfo> findByTitle(
            @Parameter(description = "Album title") @RequestParam String title) {
        return albumRepository.findByTitle(title);
    }

    @Operation(summary = "Find album by title, artist and release year",
            description = "Retrieve a specific album by its title, artist and release year.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved the album"),
            @ApiResponse(responseCode = "404", description = "Album not found")
    })
    @GetMapping("/search/findByTitleAndArtistAndReleaseYear")
    public ResponseEntity<AlbumInfo> findByTitleAndArtistAndReleaseYear(
            @Parameter(description = "Album title") @RequestParam String title,
            @Parameter(description = "Artist name") @RequestParam String artist,
            @Parameter(description = "Release year") @RequestParam Integer releaseYear) {
        Optional<AlbumInfo> album = albumRepository.findByTitleAndArtistAndReleaseYear(title, artist, releaseYear);
        return album.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Property reference controller methods

    @Operation(summary = "Get track list for an album", description = "Retrieve all songs in a specific album.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved track list"),
            @ApiResponse(responseCode = "404", description = "Album not found")
    })
    @GetMapping("/{id}/trackList")
    public ResponseEntity<List<Song>> getAlbumTrackList(
            @Parameter(description = "Album ID") @PathVariable Long id) {
        Optional<AlbumInfo> album = albumRepository.findById(id);
        if (album.isPresent()) {
            return ResponseEntity.ok(album.get().getTrackList());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Get specific track from an album",
            description = "Retrieve a specific song from an album's track list.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved track"),
            @ApiResponse(responseCode = "404", description = "Album or track not found")
    })
    @GetMapping("/{id}/trackList/{propertyId}")
    public ResponseEntity<Song> getAlbumTrack(
            @Parameter(description = "Album ID") @PathVariable Long id,
            @Parameter(description = "Track ID") @PathVariable Long propertyId) {
        // Implementation would typically be provided by Spring Data REST
        // For documentation purposes only
        return null;
    }

    @Operation(summary = "Update track list for an album",
            description = "Replace the entire track list of an album.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Track list updated successfully"),
            @ApiResponse(responseCode = "404", description = "Album not found")
    })
    @PutMapping("/{id}/trackList")
    public ResponseEntity<Void> updateAlbumTrackList(
            @Parameter(description = "Album ID") @PathVariable Long id,
            @RequestBody(description = "New track list")
            @org.springframework.web.bind.annotation.RequestBody List<Song> trackList) {
        // Implementation would typically be provided by Spring Data REST
        // For documentation purposes only
        return null;
    }

    @Operation(summary = "Partially update track list for an album",
            description = "Update specific tracks in an album's track list.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Track list updated successfully"),
            @ApiResponse(responseCode = "404", description = "Album not found")
    })
    @PatchMapping("/{id}/trackList")
    public ResponseEntity<Void> patchAlbumTrackList(
            @Parameter(description = "Album ID") @PathVariable Long id,
            @RequestBody(description = "Track list updates")
            @org.springframework.web.bind.annotation.RequestBody List<Song> trackList) {
        // Implementation would typically be provided by Spring Data REST
        // For documentation purposes only
        return null;
    }

    @Operation(summary = "Delete entire track list from an album",
            description = "Remove all tracks from an album.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Track list deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Album not found")
    })
    @DeleteMapping("/{id}/trackList")
    public ResponseEntity<Void> deleteAlbumTrackList(
            @Parameter(description = "Album ID") @PathVariable Long id) {
        // Implementation would typically be provided by Spring Data REST
        // For documentation purposes only
        return null;
    }

    @Operation(summary = "Delete specific track from an album",
            description = "Remove a single track from an album's track list.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Track deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Album or track not found")
    })
    @DeleteMapping("/{id}/trackList/{propertyId}")
    public ResponseEntity<Void> deleteAlbumTrack(
            @Parameter(description = "Album ID") @PathVariable Long id,
            @Parameter(description = "Track ID") @PathVariable Long propertyId) {
        // Implementation would typically be provided by Spring Data REST
        // For documentation purposes only
        return null;
    }
}