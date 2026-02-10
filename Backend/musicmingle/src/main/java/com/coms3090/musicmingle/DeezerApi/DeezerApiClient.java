package com.coms3090.musicmingle.DeezerApi;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class DeezerApiClient {
    private static final String API_BASE_URL = "https://api.deezer.com";
    private final OkHttpClient httpClient;

    public DeezerApiClient() {
        this.httpClient = new OkHttpClient();
    }

    /**
     * Search for tracks based on a query string
     */
    public List<DeezerTrack> searchTracks(String query, int limit) throws IOException {
        String encodedQuery = java.net.URLEncoder.encode(query, "UTF-8");
        String url = API_BASE_URL + "/search?q=" + encodedQuery + "&limit=" + limit;

        Request request = new Request.Builder()
                .url(url)
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Failed to search tracks: " + response);
            }

            String responseBody = response.body().string();
            JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();

            List<DeezerTrack> tracks = new ArrayList<>();
            JsonArray items = jsonResponse.getAsJsonArray("data");

            for (int i = 0; i < items.size(); i++) {
                JsonObject item = items.get(i).getAsJsonObject();

                String id = item.get("id").getAsString();
                String title = item.get("title").getAsString();

                // Get artist name
                JsonObject artist = item.getAsJsonObject("artist");
                String artistName = artist.get("name").getAsString();

                // Get album cover
                JsonObject album = item.getAsJsonObject("album");
                String albumCover = album.get("cover_medium").getAsString();

                // Deezer always provides a preview URL for tracks
                String previewUrl = item.get("preview").getAsString();

                tracks.add(new DeezerTrack(id, title, artistName, previewUrl, albumCover));
            }

            return tracks;
        }
    }

    /**
     * Get a specific track by ID
     */
    public DeezerTrack getTrack(String trackId) throws IOException {
        String url = API_BASE_URL + "/track/" + trackId;

        Request request = new Request.Builder()
                .url(url)
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Failed to get track: " + response);
            }

            String responseBody = response.body().string();
            JsonObject track = JsonParser.parseString(responseBody).getAsJsonObject();

            String id = track.get("id").getAsString();
            String title = track.get("title").getAsString();

            // Get artist name
            JsonObject artist = track.getAsJsonObject("artist");
            String artistName = artist.get("name").getAsString();

            // Get album cover
            JsonObject album = track.getAsJsonObject("album");
            String albumCover = album.get("cover_medium").getAsString();

            // Get preview URL
            String previewUrl = track.get("preview").getAsString();

            return new DeezerTrack(id, title, artistName, previewUrl, albumCover);
        }
    }

    /**
     * Get chart tracks
     */
    public List<DeezerTrack> getChartTracks(int limit) throws IOException {
        String url = API_BASE_URL + "/chart/0/tracks?limit=" + limit;

        Request request = new Request.Builder()
                .url(url)
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Failed to get chart tracks: " + response);
            }

            String responseBody = response.body().string();
            JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();

            List<DeezerTrack> tracks = new ArrayList<>();
            JsonArray items = jsonResponse.getAsJsonArray("data");

            for (int i = 0; i < items.size(); i++) {
                JsonObject item = items.get(i).getAsJsonObject();

                String id = item.get("id").getAsString();
                String title = item.get("title").getAsString();

                // Get artist name
                JsonObject artist = item.getAsJsonObject("artist");
                String artistName = artist.get("name").getAsString();

                // Get album cover
                JsonObject album = item.getAsJsonObject("album");
                String albumCover = album.get("cover_medium").getAsString();

                // Deezer always provides a preview URL for tracks
                String previewUrl = item.get("preview").getAsString();

                tracks.add(new DeezerTrack(id, title, artistName, previewUrl, albumCover));
            }

            return tracks;
        }
    }
}