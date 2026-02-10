package com.example.musicmingle;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Log;

import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.text.Editable;
import android.text.TextWatcher;

import java.util.ArrayList;
import java.util.List;

public class MusicPreviewActivity extends AppCompatActivity {

    private EditText searchEditText;
    private Button searchButton, playPauseButton, goToFavoritesButton, favoriteButton, backToHomeButton;
    private TextView trackTitle, trackArtist, currentTime, totalTime;
    private SeekBar seekBar;
    private ImageView albumCover;
    private String previewUrl;
    private String currentTrackId;
    private boolean isPlaying = false;
    private MediaPlayer mediaPlayer;
    private int totalLengthTime;
    private boolean isCurrentlyFavorite = false;
    private String username;
    private static final String BACKEND_URL = "http://coms-3090-021.class.las.iastate.edu:8080/api/favorites";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_music_preview);

        searchButton = findViewById(R.id.searchButton);
        playPauseButton = findViewById(R.id.playPauseButton);
        trackTitle = findViewById(R.id.trackTitle);
        trackArtist = findViewById(R.id.trackArtist);
        albumCover = findViewById(R.id.albumCover);
        currentTime = findViewById(R.id.currentTime);
        totalTime = findViewById(R.id.totalTime);
        seekBar = findViewById(R.id.seekBar);
        goToFavoritesButton = findViewById(R.id.goToFavoritesButton);
        backToHomeButton = findViewById(R.id.backToHomeButton);
        favoriteButton = findViewById(R.id.favoriteButton);

        searchEditText = findViewById(R.id.searchEditText);
        AutoCompleteTextView autoCompleteTextView = (AutoCompleteTextView) searchEditText;
        ArrayAdapter<String> suggestionAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line);
        autoCompleteTextView.setAdapter(suggestionAdapter);

        autoCompleteTextView.setOnItemClickListener((parent, view, position, id) -> {
            String selected = (String) parent.getItemAtPosition(position);
            String title = selected.split(" - ")[0];
            searchTrack(title);
        });

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("username")) {
            username = intent.getStringExtra("username");
            Log.d("MusicPreviewActivity", "Retrieved userId from Intent: " + username);
            if (username == null || username.isEmpty()) {
                Log.e("MusicPreviewActivity", "Error: Retrieved userId from Intent is null or empty.");
                Toast.makeText(this, "Error: User ID not found.", Toast.LENGTH_SHORT).show();
            } else {
            }
        } else {
            Log.e("MusicPreviewActivity", "Error: No userId extra found in the Intent.");
            Toast.makeText(this, "Error: User ID not passed to this screen.", Toast.LENGTH_SHORT).show();
        }

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 1) {
                    fetchSuggestions(s.toString(), suggestionAdapter);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        searchButton.setOnClickListener(v -> {
            String query = searchEditText.getText().toString();
            if (!query.isEmpty()) {
                searchTrack(query);
            } else {
                Toast.makeText(MusicPreviewActivity.this, "Please enter a search query", Toast.LENGTH_SHORT).show();
            }
        });

        playPauseButton.setOnClickListener(v -> {
            if (isPlaying) {
                if (mediaPlayer != null) {
                    mediaPlayer.pause();
                    playPauseButton.setText("Play");
                }
            } else {
                if (mediaPlayer == null) {
                    if (previewUrl != null && !previewUrl.isEmpty()) {
                        initializeMediaPlayer();
                    } else {
                        Toast.makeText(MusicPreviewActivity.this, "No preview URL", Toast.LENGTH_SHORT).show();
                        return;
                    }
                } else {
                    mediaPlayer.start();
                }
                playPauseButton.setText("Pause");
            }
            isPlaying = !isPlaying;
        });

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null) {
                    mediaPlayer.seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        goToFavoritesButton.setOnClickListener(v -> {
            Log.d("MusicPreviewActivity", "Starting FavoritesActivity with userId: " + username);
            Intent intentToFavorites = new Intent(MusicPreviewActivity.this, FavoritesActivity.class);
            intentToFavorites.putExtra("userId", username);
            startActivity(intentToFavorites);
        });

        favoriteButton.setOnClickListener(v -> {
            if (currentTrackId != null && !currentTrackId.isEmpty()) {
                if (isCurrentlyFavorite) {
                    removeFromFavorites(username, currentTrackId);
                } else {
                    addToFavorites(username, currentTrackId);
                }
            } else {
                Toast.makeText(MusicPreviewActivity.this, "No track to add/delete from favorites", Toast.LENGTH_SHORT).show();
            }
        });

        backToHomeButton.setOnClickListener(v -> {
            Intent intentToHome = new Intent(MusicPreviewActivity.this, HomeFragment.class);
            startActivity(intentToHome);
        });
    }

    private void fetchSuggestions(String query, ArrayAdapter<String> adapter) {
        String url = "https://api.deezer.com/search?q=" + query + "&limit=5";

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray suggestions = response.getJSONArray("data");
                        List<String> suggestionList = new ArrayList<>();
                        for (int i = 0; i < suggestions.length(); i++) {
                            JSONObject track = suggestions.getJSONObject(i);
                            String title = track.getString("title");
                            String artist = track.getJSONObject("artist").getString("name");
                            suggestionList.add(title + " - " + artist);
                        }
                        adapter.clear();
                        adapter.addAll(suggestionList);
                        adapter.notifyDataSetChanged();
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Log.e("SuggestionError", "Error fetching suggestions: " + error.toString())
        );

        Volley.newRequestQueue(this).add(request);
    }

    private void checkFavoriteStatus(String userId, String trackId) {
        String url = BACKEND_URL +"/"+ userId + "/check/" + trackId;

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        boolean isFavorite = response.getBoolean("isFavorite");
                        isCurrentlyFavorite = isFavorite;
                        updateFavoriteButtonUI();
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Log.e("MusicPreviewActivity", "Error parsing favorite check response: " + e.getMessage());
                    }
                }, error -> {
            Log.e("MusicPreviewActivity", "Error checking favorite status: " + error.toString());
            isCurrentlyFavorite = false;
            updateFavoriteButtonUI();
        });
        Volley.newRequestQueue(this).add(jsonObjectRequest);
    }

    private void addToFavorites(String userId, String trackId) {
//        String url = "http://localhost:8080/api/favorites/" + userId + "/add";
        String url = BACKEND_URL +"/"+ userId + "/add";
        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("trackId", trackId);
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error creating request body", Toast.LENGTH_SHORT).show();
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, jsonBody,
                response -> {
                    Toast.makeText(MusicPreviewActivity.this, "Added to favorites", Toast.LENGTH_SHORT).show();
                    isCurrentlyFavorite = true;
                    updateFavoriteButtonUI();
                    Log.d("AddToFavorites", "Response: " + response.toString());

                }, error -> {String errorMessage = "Failed to add to favorites";
            if (error.networkResponse != null && error.networkResponse.statusCode == 404) {
                errorMessage = "Error: Track or user not found";
            } else if (error instanceof VolleyError) {
                errorMessage = "Volley error: " + error.getMessage();
            }
            Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show();
            Log.e("AddToFavorites", "Error: " + error.toString());
            if (error.networkResponse != null) {
                Log.e("AddToFavorites", "Status Code: " + error.networkResponse.statusCode);
                try {
                    String responseBody = new String(error.networkResponse.data, "UTF-8");
                    Log.e("AddToFavorites", "Response Body: " + responseBody);
                } catch (java.io.UnsupportedEncodingException e) {
                    e.printStackTrace();
                }
            }
        });
        queue.add(request);
    }

    private void removeFromFavorites(String userId, String trackId) {
        String url = BACKEND_URL +"/"+ userId + "/remove/" + trackId;

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.DELETE, url, null,
                response -> {
                    Toast.makeText(MusicPreviewActivity.this, "Deleted from favorites", Toast.LENGTH_SHORT).show();
                    isCurrentlyFavorite = false;
                    updateFavoriteButtonUI();
                }, error -> {
            Toast.makeText(MusicPreviewActivity.this, "Error deleting from favorites: " + error.toString(), Toast.LENGTH_SHORT).show();
        });
        Volley.newRequestQueue(this).add(jsonObjectRequest);
    }

    private void updateFavoriteButtonUI() {
        if (isCurrentlyFavorite) {
            favoriteButton.setText("Delete Favorite");
        } else {
            favoriteButton.setText("Add to Favorites");
        }
    }

    private void initializeMediaPlayer() {
        try {
            if (previewUrl != null && !previewUrl.isEmpty()) {
                mediaPlayer = new MediaPlayer();
                mediaPlayer.setDataSource(previewUrl);
                mediaPlayer.prepareAsync();
                mediaPlayer.setOnPreparedListener(mp -> {
                    mp.start();
                    totalLengthTime = mp.getDuration();
                    seekBar.setMax(totalLengthTime);
                    updateSeekBar();
                    updateTotalTime(totalLengthTime);
                    playPauseButton.setText("Pause");
                    isPlaying = true;
                });
                mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                    Log.e("MusicPreviewActivity", "MediaPlayer Error: what = " + what + ", extra = " + extra);
                    return true;
                });
            } else {
                Toast.makeText(MusicPreviewActivity.this, "No preview URL", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateTotalTime(int totalTimeMillis) {
        int min = totalTimeMillis / 1000 / 60;
        int sec = (totalTimeMillis / 1000) % 60;
        totalTime.setText(String.format("%02d:%02d", min, sec));
    }

    private void updateSeekBar() {
        if (mediaPlayer != null) {
            int currentPosition = mediaPlayer.getCurrentPosition();
            seekBar.setProgress(currentPosition);
            updateCurrentTime(currentPosition);
            seekBar.postDelayed(this::updateSeekBar, 1000);
        }
    }


    private void updateCurrentTime(int currentPosition) {
        int min = currentPosition / 1000 / 60;
        int sec = (currentPosition / 1000) % 60;
        currentTime.setText(String.format("%02d:%02d", min, sec));
    }

    private void searchTrack(String query) {
        String url = "https://api.deezer.com/search?q=" + query + "&limit=1";

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONObject data = response.getJSONArray("data").getJSONObject(0);
                        String title = data.getString("title");
                        String artist = data.getJSONObject("artist").getString("name");
                        String albumCoverUrl = data.getJSONObject("album").getString("cover_medium");
                        previewUrl = data.getString("preview");
                        currentTrackId = String.valueOf(data.getInt("id"));

                        trackTitle.setText(title);
                        trackArtist.setText(artist);
                        Glide.with(MusicPreviewActivity.this)
                                .load(albumCoverUrl)
                                .into(albumCover);
                        albumCover.setTag(albumCoverUrl); // keep url just in case

                        if (username != null && !username.isEmpty() && currentTrackId != null && !currentTrackId.isEmpty()) {
                            checkFavoriteStatus(username, currentTrackId);
                        } else {
                            Log.w("MusicPreviewActivity", "userId or currentTrackId is null, cannot check favorite status.");
                            isCurrentlyFavorite = false;
                            updateFavoriteButtonUI();
                        }

                        if (previewUrl != null && !previewUrl.isEmpty()) {
                            Toast.makeText(MusicPreviewActivity.this, "Preview URL loaded", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(MusicPreviewActivity.this, "No preview available", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }, error -> {
            Toast.makeText(MusicPreviewActivity.this, "Error fetching track", Toast.LENGTH_SHORT).show();
        });
        Volley.newRequestQueue(this).add(jsonObjectRequest);
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}