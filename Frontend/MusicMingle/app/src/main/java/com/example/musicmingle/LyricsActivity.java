package com.example.musicmingle;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class LyricsActivity extends AppCompatActivity {

    private EditText searchEditText;
    private RecyclerView searchResultsRecycler;
    private LyricsSearchResultAdapter adapter;

    // store parsed search result info
    private ArrayList<String> songTitles = new ArrayList<>();
    private ArrayList<String> artistNames = new ArrayList<>();
    private ArrayList<String> songUrls = new ArrayList<>();

    // http client
    private final OkHttpClient client = new OkHttpClient();

    // constants for Genius API
    private static final String ACCESS_TOKEN = "YlIZuIh5Udsn-arwVtoHZHmjFt9FXKwnWEUVrunk6gKYIOaKGdUx6rm23GiQ4qBO"; // bearer token
    private static final String BACKEND_URL = "https://api.genius.com/search?q=";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lyrics);

        searchEditText = findViewById(R.id.searchEditText);
        searchResultsRecycler = findViewById(R.id.searchResultsRecycler);
        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        adapter = new LyricsSearchResultAdapter(songTitles, artistNames, songUrls, this::openSongUrl);
        searchResultsRecycler.setLayoutManager(new LinearLayoutManager(this));
        searchResultsRecycler.setAdapter(adapter);

        // listens for user typing in the search box
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() >= 2) {
                    searchSongs(s.toString()); // will only search if char length > 2
                }
            }
        });
    }

    // search query against Genius API & parses top song results
    private void searchSongs(String query) {
        String url = BACKEND_URL + query;

        // builds authorized GET request
        Request request = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + ACCESS_TOKEN)
                .build();

        // make async network request
        client.newCall(request).enqueue(new Callback() {
            @Override public void onFailure(Call call, IOException e) {
                // request failed
                runOnUiThread(() -> Toast.makeText(LyricsActivity.this, "Search failed", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) return;

                String responseData = response.body().string();
                try {
                    // parse JSON response from Genius API
                    JSONObject responseJson = new JSONObject(responseData);
                    JSONObject responseObject = responseJson.getJSONObject("response");
                    JSONArray hits = responseObject.getJSONArray("hits");

                    // clears previous search
                    songTitles.clear();
                    artistNames.clear();
                    songUrls.clear();

                    // extract top results
                    for (int i = 0; i < hits.length(); i++) {
                        JSONObject hit = hits.getJSONObject(i).getJSONObject("result");
                        String title = hit.getString("title");
                        String artist = hit.getJSONObject("primary_artist").getString("name");
                        String url = hit.getString("url");

                        songTitles.add(title);
                        artistNames.add(artist);
                        songUrls.add(url);
                    }
                    // notifies adapter to refresh UI
                    runOnUiThread(() -> adapter.notifyDataSetChanged());

                } catch (Exception e) {
                    Log.e("LyricsActivity", "Parsing error", e);
                }
            }
        });
    }

    // opens Genius song page in browser when user taps on a result
    private void openSongUrl(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        startActivity(intent);
    }
}