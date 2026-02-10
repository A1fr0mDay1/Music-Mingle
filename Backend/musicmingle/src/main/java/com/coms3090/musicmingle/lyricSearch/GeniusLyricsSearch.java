package com.coms3090.musicmingle.lyricSearch;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.json.JSONArray;
import org.json.JSONObject;

public class GeniusLyricsSearch {
    private static final String API_BASE_URL = "https://api.genius.com";
    private static final String CLIENT_ID = "M6OgNsMKBokir5gP2ndnSbidsoB Z9okZ9G8hT8XymveoUYvylzaTIF"; // Remove the space I added
    private static final String CLIENT_SECRET = "398aZiDrREDbyh2ep6mhaBiZbviMCYQeJC0mDs0u39b6VhY6NTpRSBJZezfZypooVUtUw5Q9UMJ6nMJsLmv2bA"; // Replace with your actual client secret
    private static final String ACCESS_TOKEN = "YlIZuIh5Udsn-arwVtoHZHmjFt9FXKwnWEUVrunk6gKYIOaKGdUx6rm23GiQ4qBO"; // Generate and add your access token

    public static void main(String[] args) {
        try {
            String searchQuery = "whatever lyrics you want to search for"; // Example search
            searchLyrics(searchQuery);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //Not tested because works with real urls
    public static void searchLyrics(String query) throws Exception {
        // URL encode the search query
        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8.toString());
        String searchUrl = API_BASE_URL + "/search?q=" + encodedQuery;

        URL url = new URL(searchUrl);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        // Set request method and headers
        connection.setRequestMethod("GET");
        connection.setRequestProperty("Authorization", "Bearer " + ACCESS_TOKEN);

        // Get response
        int responseCode = connection.getResponseCode();
        if (responseCode == HttpURLConnection.HTTP_OK) {
            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String inputLine;
            StringBuilder response = new StringBuilder();

            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();

            // Parse JSON response
            parseAndDisplayResults(response.toString());
        } else {
            System.out.println("Error: " + responseCode);
        }
    }

    private static void parseAndDisplayResults(String jsonResponse) {
        JSONObject responseJson = new JSONObject(jsonResponse);
        JSONObject responseObject = responseJson.getJSONObject("response");
        JSONArray hits = responseObject.getJSONArray("hits");

        if (hits.length() == 0) {
            System.out.println("No results found");
            return;
        }

        System.out.println("Search Results:");
        for (int i = 0; i < hits.length(); i++) {
            JSONObject hit = hits.getJSONObject(i);
            JSONObject result = hit.getJSONObject("result");

            String title = result.getString("title");
            String artist = result.getJSONObject("primary_artist").getString("name");
            String url = result.getString("url");

            System.out.println((i + 1) + ". " + title + " by " + artist);
            System.out.println("   URL: " + url);
        }
    }
}