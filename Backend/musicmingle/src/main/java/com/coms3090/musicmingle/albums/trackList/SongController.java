package com.coms3090.musicmingle.albums.trackList;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.coms3090.musicmingle.albums.AlbumInfo;
import com.coms3090.musicmingle.albums.AlbumRepository;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/songs")
public class SongController {

    @Autowired
    private SongRepository songRepository;

    @Autowired
    private AlbumRepository albumRepository;

    @Operation(summary = "Get all songs", description = "Retrieve a list of all songs.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved the list of songs"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping
    public List<Song> getAllSongs() {
        return songRepository.findAll();
    }

    @Operation(summary = "Get song by ID", description = "Retrieve a specific song by its ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved the song"),
            @ApiResponse(responseCode = "404", description = "Song not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Song> getSongById(@Parameter(description = "Song ID") @PathVariable Long id) {
        Optional<Song> song = songRepository.findById(id);
        return song.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Get songs by album ID", description = "Retrieve all songs belonging to a specific album.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved songs by album ID"),
            @ApiResponse(responseCode = "404", description = "No songs found for the specified album")
    })
    @GetMapping("/search/findByAlbumId")
    public ResponseEntity<List<Song>> getSongsByAlbumId(
            @Parameter(description = "Album ID") @RequestParam Long albumId) {
        List<Song> songs = songRepository.findByAlbumId(albumId);
        return ResponseEntity.ok(songs);
    }

    @Operation(summary = "Get songs by genre", description = "Retrieve all songs from albums of a specific genre.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved songs by genre"),
            @ApiResponse(responseCode = "404", description = "No songs found for the specified genre")
    })
    @GetMapping("/search/findByAlbum_Genre")
    public ResponseEntity<List<Song>> getSongsByGenre(
            @Parameter(description = "Genre") @RequestParam String genre) {
        List<Song> songs = songRepository.findByAlbum_Genre(genre);
        return ResponseEntity.ok(songs);
    }

    @Operation(summary = "Create a new song", description = "Add a new song to an existing album.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Song successfully created"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "Album not found")
    })
    @PostMapping
    public ResponseEntity<Song> createSong(@RequestBody(description = "Song details") @org.springframework.web.bind.annotation.RequestBody Song song) {
        // Check if album exists
        Optional<AlbumInfo> album = albumRepository.findById(song.getAlbum().getId());
        if (!album.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        // Set album and save song
        song.setAlbum(album.get());
        Song savedSong = songRepository.save(song);

        // Update album track count
        AlbumInfo updatedAlbum = album.get();
        updatedAlbum.increaseTrackCount();
        albumRepository.save(updatedAlbum);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedSong);
    }

    @Operation(summary = "Update a song", description = "Update the details of an existing song.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Song successfully updated"),
            @ApiResponse(responseCode = "404", description = "Song not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<Song> updateSong(
            @Parameter(description = "Song ID") @PathVariable Long id,
            @RequestBody(description = "Updated song details") @org.springframework.web.bind.annotation.RequestBody Song songDetails) {

        Optional<Song> existingSong = songRepository.findById(id);
        if (!existingSong.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Song song = existingSong.get();
        song.setName(songDetails.getName());
        song.setLengthInSeconds(songDetails.getLengthInSeconds());

        // If album is being changed, verify the new album exists
        if (songDetails.getAlbum() != null && songDetails.getAlbum().getId() != null) {
            Optional<AlbumInfo> newAlbum = albumRepository.findById(songDetails.getAlbum().getId());
            if (newAlbum.isPresent()) {
                song.setAlbum(newAlbum.get());
            }
        }

        Song updatedSong = songRepository.save(song);
        return ResponseEntity.ok(updatedSong);
    }

    @Operation(summary = "Partially update a song", description = "Update specific fields of an existing song.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Song successfully updated"),
            @ApiResponse(responseCode = "404", description = "Song not found")
    })
    @PatchMapping("/{id}")
    public ResponseEntity<Song> patchSong(
            @Parameter(description = "Song ID") @PathVariable Long id,
            @RequestBody(description = "Partial song details") @org.springframework.web.bind.annotation.RequestBody Song songDetails) {

        Optional<Song> existingSong = songRepository.findById(id);
        if (!existingSong.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Song song = existingSong.get();

        if (songDetails.getName() != null) {
            song.setName(songDetails.getName());
        }

        if (songDetails.getLengthInSeconds() > 0) {
            song.setLengthInSeconds(songDetails.getLengthInSeconds());
        }

        if (songDetails.getAlbum() != null && songDetails.getAlbum().getId() != null) {
            Optional<AlbumInfo> newAlbum = albumRepository.findById(songDetails.getAlbum().getId());
            if (newAlbum.isPresent()) {
                song.setAlbum(newAlbum.get());
            }
        }

        Song updatedSong = songRepository.save(song);
        return ResponseEntity.ok(updatedSong);
    }

    @Operation(summary = "Delete a song", description = "Delete a song by its ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Song successfully deleted"),
            @ApiResponse(responseCode = "404", description = "Song not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSong(@Parameter(description = "Song ID") @PathVariable Long id) {
        Optional<Song> song = songRepository.findById(id);
        if (!song.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        // Get album to update track count
        AlbumInfo album = song.get().getAlbum();

        // Delete song
        songRepository.deleteById(id);

        // Update album track count
        if (album != null) {
            album.setTrackCount(album.getTrackCount() - 1);
            albumRepository.save(album);
        }

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get album of a song", description = "Retrieve the album that contains this song.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved the album"),
            @ApiResponse(responseCode = "404", description = "Song not found")
    })
    @GetMapping("/{id}/album")
    public ResponseEntity<AlbumInfo> getSongAlbum(@Parameter(description = "Song ID") @PathVariable Long id) {
        Optional<Song> song = songRepository.findById(id);
        if (!song.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(song.get().getAlbum());
    }

    @Operation(summary = "Set album for a song", description = "Associate an album with a song.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Album association updated successfully"),
            @ApiResponse(responseCode = "404", description = "Song or album not found")
    })
    @PutMapping("/{id}/album")
    public ResponseEntity<Void> setAlbumForSong(
            @Parameter(description = "Song ID") @PathVariable Long id,
            @RequestBody(description = "Album to set") @org.springframework.web.bind.annotation.RequestBody AlbumInfo album) {

        Optional<Song> existingSong = songRepository.findById(id);
        if (!existingSong.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Optional<AlbumInfo> existingAlbum = albumRepository.findById(album.getId());
        if (!existingAlbum.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        // Update song's album
        Song song = existingSong.get();

        // Get old album to update track count if needed
        AlbumInfo oldAlbum = song.getAlbum();

        // Set new album
        song.setAlbum(existingAlbum.get());
        songRepository.save(song);

        // Update track counts
        if (oldAlbum != null && !oldAlbum.getId().equals(album.getId())) {
            oldAlbum.setTrackCount(oldAlbum.getTrackCount() - 1);
            albumRepository.save(oldAlbum);
        }

        AlbumInfo newAlbum = existingAlbum.get();
        newAlbum.increaseTrackCount();
        albumRepository.save(newAlbum);

        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Delete album association from song", description = "Remove the album association from a song.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "400", description = "Operation not allowed - songs must belong to an album"),
            @ApiResponse(responseCode = "404", description = "Song not found")
    })
    @DeleteMapping("/{id}/album")
    public ResponseEntity<Void> deleteAlbumFromSong(@Parameter(description = "Song ID") @PathVariable Long id) {
        // This operation is not allowed as songs must belong to an album
        return ResponseEntity.badRequest().build();
    }
}