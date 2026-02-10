package com.coms3090.musicmingle.johnTests;

import com.coms3090.musicmingle.albums.AlbumInfo;
import com.coms3090.musicmingle.albums.AlbumInfoController;
import com.coms3090.musicmingle.albums.AlbumRepository;
import com.coms3090.musicmingle.albums.trackList.Song;
import com.coms3090.musicmingle.albums.trackList.SongController;
import com.coms3090.musicmingle.albums.trackList.SongRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AlbumAndSongTest {

    @Mock
    private AlbumRepository albumRepository;

    @Mock
    private SongRepository songRepository;

    @InjectMocks
    private AlbumInfoController albumController;

    @InjectMocks
    private SongController songController;

    private AlbumInfo testAlbum;
    private Song testSong;
    private final Long albumId = 1L;
    private final Long songId = 1L;

    @BeforeEach
    public void setup() {
        // Set up test album
        testAlbum = new AlbumInfo();
        testAlbum.setTitle("Test Album");
        testAlbum.setArtist("Test Artist");
        testAlbum.setReleaseYear(2023);
        testAlbum.setGenre("Test Genre");
        testAlbum.setTrackCount(1);
        testAlbum.setTrackList(new ArrayList<>());

        // Set up test song
        testSong = new Song("Test Song", 180, testAlbum);
        testAlbum.getTrackList().add(testSong);
    }

    // Album Controller Tests
    @Test
    public void testGetAlbumById() {
        when(albumRepository.findById(albumId)).thenReturn(Optional.of(testAlbum));

        ResponseEntity<AlbumInfo> response = albumController.getAlbumById(albumId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(testAlbum, response.getBody());
        verify(albumRepository).findById(albumId);
    }

    @Test
    public void testCreateAlbum() {
        when(albumRepository.findByTitleAndArtistAndReleaseYear(
                testAlbum.getTitle(), testAlbum.getArtist(), testAlbum.getReleaseYear()))
                .thenReturn(Optional.empty());
        when(albumRepository.save(any(AlbumInfo.class))).thenReturn(testAlbum);

        ResponseEntity<AlbumInfo> response = albumController.createAlbum(testAlbum);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(testAlbum, response.getBody());
        verify(albumRepository).save(any(AlbumInfo.class));
    }

    @Test
    public void testCreateAlbumAlreadyExists() {
        when(albumRepository.findByTitleAndArtistAndReleaseYear(
                testAlbum.getTitle(), testAlbum.getArtist(), testAlbum.getReleaseYear()))
                .thenReturn(Optional.of(testAlbum));

        ResponseEntity<AlbumInfo> response = albumController.createAlbum(testAlbum);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(testAlbum, response.getBody());
        verify(albumRepository, never()).save(any(AlbumInfo.class));
    }

    @Test
    public void testUpdateAlbum() {
        AlbumInfo updatedAlbum = new AlbumInfo();
        updatedAlbum.setTitle("Updated Album");
        updatedAlbum.setArtist("Updated Artist");
        updatedAlbum.setReleaseYear(2024);
        updatedAlbum.setGenre("Updated Genre");

        when(albumRepository.findById(albumId)).thenReturn(Optional.of(testAlbum));
        when(albumRepository.save(any(AlbumInfo.class))).thenReturn(testAlbum);

        ResponseEntity<AlbumInfo> response = albumController.updateAlbum(albumId, updatedAlbum);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Updated Album", testAlbum.getTitle());
        assertEquals("Updated Artist", testAlbum.getArtist());
        assertEquals(2024, testAlbum.getReleaseYear());
        assertEquals("Updated Genre", testAlbum.getGenre());
        verify(albumRepository).save(testAlbum);
    }

    @Test
    public void testDeleteAlbum() {
        when(albumRepository.findById(albumId)).thenReturn(Optional.of(testAlbum));
        doNothing().when(albumRepository).delete(any(AlbumInfo.class));
        doNothing().when(songRepository).delete(any(Song.class));

        ResponseEntity<Void> response = albumController.deleteAlbum(albumId);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(albumRepository).delete(testAlbum);
        verify(songRepository).delete(any(Song.class));
    }

    @Test
    public void testFindAlbumByGenre() {
        List<AlbumInfo> albums = Collections.singletonList(testAlbum);
        when(albumRepository.findByGenre("Test Genre")).thenReturn(albums);

        List<AlbumInfo> result = albumController.findByGenre("Test Genre");

        assertEquals(1, result.size());
        assertEquals(testAlbum, result.get(0));
        verify(albumRepository).findByGenre("Test Genre");
    }

    // Song Controller Tests
    @Test
    public void testGetSongById() {
        when(songRepository.findById(songId)).thenReturn(Optional.of(testSong));

        ResponseEntity<Song> response = songController.getSongById(songId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(testSong, response.getBody());
        verify(songRepository).findById(songId);
    }

    @Test
    public void testUpdateSong() {
        Song updatedSong = new Song();
        updatedSong.setName("Updated Song");
        updatedSong.setLengthInSeconds(240);

        when(songRepository.findById(songId)).thenReturn(Optional.of(testSong));
        when(songRepository.save(any(Song.class))).thenReturn(testSong);

        ResponseEntity<Song> response = songController.updateSong(songId, updatedSong);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Updated Song", testSong.getName());
        assertEquals(240, testSong.getLengthInSeconds());
        verify(songRepository).save(testSong);
    }

    @Test
    public void testDeleteSong() {
        when(songRepository.findById(songId)).thenReturn(Optional.of(testSong));
        doNothing().when(songRepository).deleteById(songId);

        ResponseEntity<Void> response = songController.deleteSong(songId);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(songRepository).deleteById(songId);
        verify(albumRepository).save(testAlbum); // Album track count should be updated
    }

    @Test
    public void testGetSongsByAlbumId() {
        List<Song> songs = Collections.singletonList(testSong);
        when(songRepository.findByAlbumId(albumId)).thenReturn(songs);

        ResponseEntity<List<Song>> response = songController.getSongsByAlbumId(albumId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        assertEquals(testSong, response.getBody().get(0));
        verify(songRepository).findByAlbumId(albumId);
    }

    @Test
    public void testGetSongsByGenre() {
        List<Song> songs = Collections.singletonList(testSong);
        when(songRepository.findByAlbum_Genre("Test Genre")).thenReturn(songs);

        ResponseEntity<List<Song>> response = songController.getSongsByGenre("Test Genre");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        assertEquals(testSong, response.getBody().get(0));
        verify(songRepository).findByAlbum_Genre("Test Genre");
    }

    @Test
    public void testGetSongAlbum() {
        when(songRepository.findById(songId)).thenReturn(Optional.of(testSong));

        ResponseEntity<AlbumInfo> response = songController.getSongAlbum(songId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(testAlbum, response.getBody());
        verify(songRepository).findById(songId);
    }

    // Entity Model Tests
    @Test
    public void testAlbumInfoProperties() {
        AlbumInfo album = new AlbumInfo();
        album.setTitle("Test Album");
        album.setArtist("Test Artist");
        album.setReleaseYear(2023);
        album.setGenre("Test Genre");
        album.setTrackCount(5);

        assertEquals("Test Album", album.getTitle());
        assertEquals("Test Artist", album.getArtist());
        assertEquals(2023, album.getReleaseYear());
        assertEquals("Test Genre", album.getGenre());
        assertEquals(5, album.getTrackCount());
    }

    @Test
    public void testSongProperties() {
        Song song = new Song();
        song.setName("Test Song");
        song.setLengthInSeconds(180);
        song.setAlbum(testAlbum);

        assertEquals("Test Song", song.getName());
        assertEquals(180, song.getLengthInSeconds());
        assertEquals(testAlbum, song.getAlbum());
    }

    @Test
    public void testIncreaseTrackCount() {
        int initialCount = testAlbum.getTrackCount();
        testAlbum.increaseTrackCount();
        assertEquals(initialCount + 1, testAlbum.getTrackCount());
    }

}