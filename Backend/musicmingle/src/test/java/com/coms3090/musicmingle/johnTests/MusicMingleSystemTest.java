package com.coms3090.musicmingle.johnTests;

import com.coms3090.musicmingle.DeezerApi.DeezerApiClient;
import com.coms3090.musicmingle.DeezerApi.DeezerTrack;
import com.coms3090.musicmingle.favorites.*;
import com.coms3090.musicmingle.lyricSearch.GeniusLyricsSearch;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.WebRequest;

import java.io.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MusicMingleSystemTest {

    @Mock
    private FavoriteRepository favoriteRepo;

    @Mock
    private DeezerApiClient deezerApiClient;

    @Mock
    private WebRequest webRequest;

    @InjectMocks
    private FavoriteService favoriteService;

    private FavoriteController controller;
    private GlobalExceptionHandler exceptionHandler;

    private final String userId = "testUser123";
    private final String trackId = "track789";

    private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final String currentDateTime = LocalDateTime.now().format(formatter);

    @BeforeEach
    public void setup() {
        controller = new FavoriteController(favoriteService);
        exceptionHandler = new GlobalExceptionHandler();
    }

    // Helper method to create a sample favorite
    private Favorite createSampleFavorite() {
        Favorite favorite = new Favorite(
                userId,
                trackId,
                "Test Song",
                "Test Artist",
                "https://example.com/cover.jpg",
                "https://example.com/preview.mp3",
                currentDateTime
        );
        favorite.setId(1L);
        return favorite;
    }

    // Helper method to create a sample Deezer track
    private DeezerTrack createSampleDeezerTrack() {
        return new DeezerTrack(
                trackId,
                "Test Song",
                "Test Artist",
                "https://example.com/preview.mp3",
                "https://example.com/cover.jpg"
        );
    }

    // Test data source for parameterized tests
    private static Stream<Arguments> provideFavoritesData() {
        return Stream.of(
                Arguments.of("user1", "track1", "Song 1", "Artist 1"),
                Arguments.of("user2", "track2", "Song 2", "Artist 2"),
                Arguments.of("user3", "track3", "Song 3", "Artist 3")
        );
    }

    @Test
    public void testGetUserFavorites() {
        // Arrange
        List<Favorite> expectedFavorites = Arrays.asList(
                createSampleFavorite(),
                createSampleFavorite()
        );
        when(favoriteRepo.findByUserId(userId)).thenReturn(expectedFavorites);

        // Act
        List<Favorite> actualFavorites = favoriteService.getUserFavorites(userId);
        ResponseEntity<List<Favorite>> response = controller.getUserFavorites(userId);

        // Assert
        assertEquals(expectedFavorites.size(), actualFavorites.size());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedFavorites.size(), response.getBody().size());
        verify(favoriteRepo, times(2)).findByUserId(userId);
    }

    @Test
    public void testIsTrackFavorited() {
        // Arrange
        when(favoriteRepo.existsByUserIdAndTrackId(userId, trackId)).thenReturn(true);

        // Act
        boolean isFavorited = favoriteService.isTrackFavorited(userId, trackId);
        ResponseEntity<Map<String, Boolean>> response = controller.checkFavorite(userId, trackId);

        // Assert
        assertTrue(isFavorited);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().get("isFavorite"));
        verify(favoriteRepo, times(2)).existsByUserIdAndTrackId(userId, trackId);
    }

    @Test
    public void testAddToFavorites_NewFavorite() throws IOException {
        // Arrange
        DeezerTrack track = createSampleDeezerTrack();
        Map<String, String> requestBody = Map.of("trackId", trackId);

        when(deezerApiClient.getTrack(trackId)).thenReturn(track);
        when(favoriteRepo.existsByUserIdAndTrackId(userId, trackId)).thenReturn(false);
        when(favoriteRepo.save(any(Favorite.class))).thenAnswer(invocation -> {
            Favorite saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        // Act
        Favorite addedFavorite = favoriteService.addToFavorites(userId, trackId);
        ResponseEntity<?> response = controller.addToFavorites(userId, requestBody);

        // Assert
        assertNotNull(addedFavorite);
        assertEquals(track.getTitle(), addedFavorite.getTitle());
        assertEquals(track.getArtist(), addedFavorite.getArtist());
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(favoriteRepo, times(2)).existsByUserIdAndTrackId(userId, trackId);
        verify(favoriteRepo, times(2)).save(any(Favorite.class));
    }

    @Test
    public void testAddToFavorites_AlreadyExists() throws IOException {
        // Arrange
        Favorite existingFavorite = createSampleFavorite();
        Map<String, String> requestBody = Map.of("trackId", trackId);

        when(favoriteRepo.existsByUserIdAndTrackId(userId, trackId)).thenReturn(true);
        when(favoriteRepo.findByUserIdAndTrackId(userId, trackId)).thenReturn(Optional.of(existingFavorite));

        // Act
        Favorite result = favoriteService.addToFavorites(userId, trackId);
        ResponseEntity<?> response = controller.addToFavorites(userId, requestBody);

        // Assert
        assertEquals(existingFavorite, result);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(favoriteRepo, never()).save(any(Favorite.class));
    }

    @Test
    public void testAddToFavorites_MissingTrackId() {
        // Arrange
        Map<String, String> requestBody = new HashMap<>();

        // Act
        ResponseEntity<?> response = controller.addToFavorites(userId, requestBody);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(((Map<?, ?>)response.getBody()).containsKey("error"));
    }

    @Test
    public void testRemoveFromFavorites() {
        // Arrange
        doNothing().when(favoriteRepo).deleteByUserIdAndTrackId(userId, trackId);

        // Act
        favoriteService.removeFromFavorites(userId, trackId);
        ResponseEntity<?> response = controller.removeFromFavorites(userId, trackId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(favoriteRepo, times(2)).deleteByUserIdAndTrackId(userId, trackId);
    }

    @Test
    public void testGetFavorite_Found() {
        // Arrange
        Favorite favorite = createSampleFavorite();
        when(favoriteRepo.findByUserIdAndTrackId(userId, trackId)).thenReturn(Optional.of(favorite));

        // Act
        Optional<Favorite> result = favoriteService.getFavorite(userId, trackId);
        ResponseEntity<?> response = controller.getFavorite(userId, trackId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(favorite, result.get());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(favoriteRepo, times(2)).findByUserIdAndTrackId(userId, trackId);
    }

    @Test
    public void testGetFavorite_NotFound() {
        // Arrange
        when(favoriteRepo.findByUserIdAndTrackId(userId, trackId)).thenReturn(Optional.empty());

        // Act
        Optional<Favorite> result = favoriteService.getFavorite(userId, trackId);
        ResponseEntity<?> response = controller.getFavorite(userId, trackId);

        // Assert
        assertFalse(result.isPresent());
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(favoriteRepo, times(2)).findByUserIdAndTrackId(userId, trackId);
    }

    @Test
    public void testUpdateFavorite_Found() {
        // Arrange
        Favorite existingFavorite = createSampleFavorite();
        Favorite updatedFields = new Favorite();
        updatedFields.setTitle("Updated Title");
        updatedFields.setArtist("Updated Artist");

        when(favoriteRepo.findById(1L)).thenReturn(Optional.of(existingFavorite));
        when(favoriteRepo.save(any(Favorite.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        Favorite result = favoriteService.updateFavorite(1L, updatedFields);
        ResponseEntity<?> response = controller.updateFavorite(1L, updatedFields);

        // Assert
        assertNotNull(result);
        assertEquals("Updated Title", result.getTitle());
        assertEquals("Updated Artist", result.getArtist());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(favoriteRepo, times(2)).findById(1L);
        verify(favoriteRepo, times(2)).save(any(Favorite.class));
    }

    @Test
    public void testUpdateFavorite_NotFound() {
        // Arrange
        Favorite updatedFields = new Favorite();
        updatedFields.setTitle("Updated Title");

        when(favoriteRepo.findById(1L)).thenReturn(Optional.empty());

        // Act
        Favorite result = favoriteService.updateFavorite(1L, updatedFields);
        ResponseEntity<?> response = controller.updateFavorite(1L, updatedFields);

        // Assert
        assertNull(result);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(favoriteRepo, times(2)).findById(1L);
        verify(favoriteRepo, never()).save(any(Favorite.class));
    }

    @Test
    public void testDeleteFavorite() {
        // Arrange
        Long favoriteId = 1L;
        doNothing().when(favoriteRepo).deleteById(favoriteId);

        // Act
        favoriteService.deleteFavorite(favoriteId);
        ResponseEntity<?> response = controller.deleteFavorite(favoriteId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(favoriteRepo, times(2)).deleteById(favoriteId);
    }

    @Test
    public void testDeleteFavorite_ExceptionHandling() {
        // Arrange
        Long favoriteId = 1L;
        doThrow(new RuntimeException("Database error")).when(favoriteRepo).deleteById(favoriteId);

        // Act
        ResponseEntity<?> response = controller.deleteFavorite(favoriteId);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(((Map<?, ?>)response.getBody()).containsKey("error"));
    }

    @ParameterizedTest
    @MethodSource("provideFavoritesData")
    public void testFavoriteCreationWithDifferentData(String userId, String trackId, String title, String artist) throws IOException {
        // Arrange
        DeezerTrack track = new DeezerTrack(
                trackId, title, artist, "https://preview.url", "https://cover.url"
        );

        when(deezerApiClient.getTrack(trackId)).thenReturn(track);
        when(favoriteRepo.existsByUserIdAndTrackId(userId, trackId)).thenReturn(false);
        when(favoriteRepo.save(any(Favorite.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        Favorite result = favoriteService.addToFavorites(userId, trackId);

        // Assert
        assertNotNull(result);
        assertEquals(title, result.getTitle());
        assertEquals(artist, result.getArtist());
        assertEquals(userId, result.getUserId());
        assertEquals(trackId, result.getTrackId());
    }

    @Test
    public void testAddToFavorites_DeezerApiError() throws IOException {
        // Arrange
        Map<String, String> requestBody = Map.of("trackId", trackId);
        IOException apiException = new IOException("API connection error");

        when(deezerApiClient.getTrack(trackId)).thenThrow(apiException);
        when(favoriteRepo.existsByUserIdAndTrackId(userId, trackId)).thenReturn(false);

        // Act & Assert
        assertThrows(IOException.class, () -> favoriteService.addToFavorites(userId, trackId));

        ResponseEntity<?> response = controller.addToFavorites(userId, requestBody);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testGlobalExceptionHandler_IOException() {
        // Arrange
        IOException exception = new IOException("API connection error");

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleIOException(exception, webRequest);

        // Assert
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertTrue(((Map<?, ?>)response.getBody()).containsKey("error"));
        assertTrue(((Map<?, ?>)response.getBody()).containsKey("message"));
    }

    @Test
    public void testGlobalExceptionHandler_FavoriteNotFoundException() {
        // Arrange
        FavoriteNotFoundException exception = new FavoriteNotFoundException("Favorite not found");

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleFavoriteNotFoundException(exception, webRequest);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertTrue(((Map<?, ?>)response.getBody()).containsKey("error"));
        assertEquals("Favorite not found", ((Map<?, ?>)response.getBody()).get("message"));
    }

    @Test
    public void testGlobalExceptionHandler_GeneralException() {
        // Arrange
        RuntimeException exception = new RuntimeException("Unexpected error");

        // Act
        ResponseEntity<Object> response = exceptionHandler.handleGeneralException(exception, webRequest);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(((Map<?, ?>)response.getBody()).containsKey("error"));
        assertEquals("Unexpected error", ((Map<?, ?>)response.getBody()).get("message"));
    }

    @Test
    public void testFavoriteEntityGettersAndSetters() {
        // Arrange
        Favorite favorite = new Favorite();
        Long id = 5L;
        String userId = "user123";
        String trackId = "track456";
        String title = "Test Song";
        String artist = "Test Artist";
        String albumCover = "https://example.com/cover.jpg";
        String previewUrl = "https://example.com/preview.mp3";
        String dateAdded = LocalDateTime.now().format(formatter);

        // Act
        favorite.setId(id);
        favorite.setUserId(userId);
        favorite.setTrackId(trackId);
        favorite.setTitle(title);
        favorite.setArtist(artist);
        favorite.setAlbumCover(albumCover);
        favorite.setPreviewUrl(previewUrl);
        favorite.setDateAdded(dateAdded);

        // Assert
        assertEquals(id, favorite.getId());
        assertEquals(userId, favorite.getUserId());
        assertEquals(trackId, favorite.getTrackId());
        assertEquals(title, favorite.getTitle());
        assertEquals(artist, favorite.getArtist());
        assertEquals(albumCover, favorite.getAlbumCover());
        assertEquals(previewUrl, favorite.getPreviewUrl());
        assertEquals(dateAdded, favorite.getDateAdded());
    }

    @Test
    public void testFavoriteConstructor() {
        // Arrange & Act
        Favorite favorite = new Favorite(
                userId,
                trackId,
                "Test Song",
                "Test Artist",
                "https://example.com/cover.jpg",
                "https://example.com/preview.mp3",
                currentDateTime
        );

        // Assert
        assertEquals(userId, favorite.getUserId());
        assertEquals(trackId, favorite.getTrackId());
        assertEquals("Test Song", favorite.getTitle());
        assertEquals("Test Artist", favorite.getArtist());
        assertEquals("https://example.com/cover.jpg", favorite.getAlbumCover());
        assertEquals("https://example.com/preview.mp3", favorite.getPreviewUrl());
        assertEquals(currentDateTime, favorite.getDateAdded());
    }

    @Test
    public void testFavoriteDefaultConstructor() {
        // Arrange & Act
        Favorite favorite = new Favorite();

        // Assert
        assertNull(favorite.getId());
        assertNull(favorite.getUserId());
        assertNull(favorite.getTrackId());
        assertNull(favorite.getTitle());
        assertNull(favorite.getArtist());
        assertNull(favorite.getAlbumCover());
        assertNull(favorite.getPreviewUrl());
        assertNull(favorite.getDateAdded());
    }

    // GeniusLyricsSearch Tests

    @Test
    public void testGeniusLyricsSearchConstruction() throws Exception {
        // Test that the class can be instantiated
        Class<?> clazz = GeniusLyricsSearch.class;
        assertNotNull(clazz);

        // Test accessing constants using reflection
        Field apiBaseUrlField = clazz.getDeclaredField("API_BASE_URL");
        apiBaseUrlField.setAccessible(true);
        assertEquals("https://api.genius.com", apiBaseUrlField.get(null));

        // Test that the required methods exist
        Method searchLyricsMethod = clazz.getDeclaredMethod("searchLyrics", String.class);
        assertNotNull(searchLyricsMethod);

        Method parseAndDisplayResultsMethod = clazz.getDeclaredMethod("parseAndDisplayResults", String.class);
        parseAndDisplayResultsMethod.setAccessible(true);
        assertNotNull(parseAndDisplayResultsMethod);
    }

    @Test
    public void testGeniusLyricsSearchParseResults() throws Exception {
        // Test the parseAndDisplayResults method with a valid JSON response
        String jsonResponse = "{\n" +
                "  \"response\": {\n" +
                "    \"hits\": [\n" +
                "      {\n" +
                "        \"result\": {\n" +
                "          \"title\": \"Sample Song\",\n" +
                "          \"primary_artist\": { \"name\": \"Sample Artist\" },\n" +
                "          \"url\": \"http://genius.com/sample\"\n" +
                "        }\n" +
                "      }\n" +
                "    ]\n" +
                "  }\n" +
                "}";

        // Redirect System.out to capture output
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        try {
            // Get the private method using reflection and invoke it
            Method parseAndDisplayResultsMethod = GeniusLyricsSearch.class.getDeclaredMethod("parseAndDisplayResults", String.class);
            parseAndDisplayResultsMethod.setAccessible(true);
            parseAndDisplayResultsMethod.invoke(null, jsonResponse);

            // Verify the output contains the expected results
            String output = outContent.toString();
            assertTrue(output.contains("Sample Song"));
            assertTrue(output.contains("Sample Artist"));
            assertTrue(output.contains("http://genius.com/sample"));
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }
    }

    @Test
    public void testGeniusLyricsSearchParseEmptyResults() throws Exception {
        // Test the parseAndDisplayResults method with an empty hits array
        String jsonResponse = "{\n" +
                "  \"response\": {\n" +
                "    \"hits\": []\n" +
                "  }\n" +
                "}";

        // Redirect System.out to capture output
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        try {
            // Get the private method using reflection and invoke it
            Method parseAndDisplayResultsMethod = GeniusLyricsSearch.class.getDeclaredMethod("parseAndDisplayResults", String.class);
            parseAndDisplayResultsMethod.setAccessible(true);
            parseAndDisplayResultsMethod.invoke(null, jsonResponse);

            // Verify the output contains the "No results found" message
            String output = outContent.toString();
            assertTrue(output.contains("No results found"));
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }
    }

    @Test
    public void testGeniusLyricsSearchMainMethod() throws Exception {
        try (MockedStatic<GeniusLyricsSearch> mockedSearch = mockStatic(GeniusLyricsSearch.class)) {
            // Only mock the searchLyrics method
            mockedSearch.when(() -> GeniusLyricsSearch.searchLyrics(anyString()))
                    .thenAnswer(invocation -> null);

            // Allow the main method to execute its real implementation
            mockedSearch.when(() -> GeniusLyricsSearch.main(any())).thenCallRealMethod();

            // Call the main method
            GeniusLyricsSearch.main(new String[]{});

            // Verify searchLyrics was called
            mockedSearch.verify(() -> GeniusLyricsSearch.searchLyrics(anyString()));
        }
    }
}