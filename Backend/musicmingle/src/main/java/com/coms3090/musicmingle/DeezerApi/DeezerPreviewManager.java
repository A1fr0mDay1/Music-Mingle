package com.coms3090.musicmingle.DeezerApi;

import javazoom.jl.player.Player;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;

/**
 * Class that manages playing Deezer preview tracks.
 * This class reuses the same core functionality as your existing PreviewPlayer,
 * but is specifically tailored for Deezer tracks.
 */
public class DeezerPreviewManager {
    private Player player;
    private boolean isPlaying = false;
    private Thread playerThread;
    private DeezerTrack currentTrack;

    /**
     * Play a Deezer track preview
     */
    public void play(DeezerTrack track) {
        // Stop any currently playing preview
        stop();

        currentTrack = track;

        playerThread = new Thread(() -> {
            try {
                // Open connection to the preview URL
                URL url = new URL(track.getPreviewUrl());
                URLConnection connection = url.openConnection();
                connection.connect();

                // Create input stream and player
                try (InputStream inputStream = connection.getInputStream();
                     BufferedInputStream bufferedInputStream = new BufferedInputStream(inputStream)) {

                    player = new Player(bufferedInputStream);
                    isPlaying = true;
                    player.play();
                    isPlaying = false;
                    currentTrack = null;
                }
            } catch (Exception e) {
                System.err.println("Error playing Deezer preview: " + e.getMessage());
                isPlaying = false;
                currentTrack = null;
            }
        });

        playerThread.start();
    }

    /**
     * Play a preview from a URL directly
     */
    public void play(String previewUrl) {
        // Stop any currently playing preview
        stop();

        playerThread = new Thread(() -> {
            try {
                // Open connection to the preview URL
                URL url = new URL(previewUrl);
                URLConnection connection = url.openConnection();
                connection.connect();

                // Create input stream and player
                try (InputStream inputStream = connection.getInputStream();
                     BufferedInputStream bufferedInputStream = new BufferedInputStream(inputStream)) {

                    player = new Player(bufferedInputStream);
                    isPlaying = true;
                    player.play();
                    isPlaying = false;
                }
            } catch (Exception e) {
                System.err.println("Error playing preview: " + e.getMessage());
                isPlaying = false;
            }
        });

        playerThread.start();
    }

    /**
     * Stop playing the current preview
     */
    public void stop() {
        if (isPlaying && player != null) {
            isPlaying = false;
            player.close();
        }

        if (playerThread != null && playerThread.isAlive()) {
            try {
                playerThread.interrupt();
                playerThread.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        currentTrack = null;
    }

    /**
     * Check if a preview is currently playing
     */
    public boolean isPlaying() {
        return isPlaying;
    }

    /**
     * Get the currently playing track (if any)
     */
    public DeezerTrack getCurrentTrack() {
        return currentTrack;
    }
}