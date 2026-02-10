package com.coms3090.musicmingle.johnTests;

import com.coms3090.musicmingle.DeezerApi.DeezerApiClient;
import com.coms3090.musicmingle.DeezerApi.DeezerAuthService;
import com.coms3090.musicmingle.DeezerApi.DeezerPreviewManager;
import com.coms3090.musicmingle.DeezerApi.DeezerTrack;
import okhttp3.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class DeezerApiTests {

    private DeezerApiClient deezerApiClient;
    private DeezerAuthService deezerAuthService;
    private DeezerPreviewManager previewManager;
    private DeezerTrack sampleTrack;

    @BeforeEach
    public void setup() {
        deezerApiClient = new DeezerApiClient();
        deezerAuthService = new DeezerAuthService();
        previewManager = new DeezerPreviewManager();
        sampleTrack = new DeezerTrack("1", "Sample Title", "Sample Artist",
                "https://example.com/sample.mp3", "https://example.com/cover.jpg");
    }

    // DeezerAuthService Tests

    @Test
    public void testIsAuthRequired() {
        assertFalse(deezerAuthService.isAuthRequired());
    }

    @Test
    public void testGetAppCredentials() {
        assertEquals("YOUR_DEEZER_APP_ID", deezerAuthService.getAppCredentials());
    }

    @Test
    public void testGetAccessTokenThrows() {
        assertThrows(UnsupportedOperationException.class,
                () -> deezerAuthService.getAccessToken("dummy_code"));
    }

    // DeezerTrack Tests

    @Test
    public void testDeezerTrackGetters() {
        assertEquals("1", sampleTrack.getId());
        assertEquals("Sample Title", sampleTrack.getTitle());
        assertEquals("Sample Artist", sampleTrack.getArtist());
        assertEquals("https://example.com/sample.mp3", sampleTrack.getPreviewUrl());
        assertEquals("https://example.com/cover.jpg", sampleTrack.getAlbumCover());
    }

    @Test
    public void testToString() {
        assertEquals("Sample Title by Sample Artist", sampleTrack.toString());
    }

    // DeezerPreviewManager Tests (basic threading behavior, mock-heavy tests not shown)

    @Test
    public void testIsPlayingDefaultFalse() {
        assertFalse(previewManager.isPlaying());
    }

    @Test
    public void testGetCurrentTrackInitiallyNull() {
        assertNull(previewManager.getCurrentTrack());
    }

    @Test
    public void testStopDoesNotThrow() {
        assertDoesNotThrow(() -> previewManager.stop());
    }

}
