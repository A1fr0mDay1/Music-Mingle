package com.example.musicmingle;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MainFeedActivity extends AppCompatActivity {

    private LinearLayout reviewContainer;
    private ScrollView scrollView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_feed);

        reviewContainer = findViewById(R.id.review_container);
        scrollView = findViewById(R.id.scroll_view);
        findViewById(R.id.post_review_button).setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("MusicMinglePrefs", MODE_PRIVATE);
            String username = prefs.getString("loggedInUser", null);
            String userId = prefs.getString("userId", null);

            Intent intent = new Intent(MainFeedActivity.this, PostReviewActivity.class);
            intent.putExtra("USERNAME", username);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });




        SharedPreferences prefs = getSharedPreferences("MusicMinglePrefs", MODE_PRIVATE);
        String loggedInUser = prefs.getString("loggedInUser", null);

        if (loggedInUser != null) {
            fetchFeedReviews(loggedInUser);
        } else {
            Toast.makeText(this, "Not logged in", Toast.LENGTH_SHORT).show();
        }

        ImageView profileIcon = findViewById(R.id.profile_icon);
        profileIcon.setOnClickListener(v -> {
            String username = prefs.getString("loggedInUser", null);
            if (username != null) {
                Intent intent = new Intent(MainFeedActivity.this, ProfileActivity.class);
                intent.putExtra("username", username);
                startActivity(intent);
            } else {
                Toast.makeText(this, "No user logged in", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchFeedReviews(String username) {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/feed?username=" + username;
        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray reviewList = response.getJSONArray("reviewList");

                        for (int i = 0; i < reviewList.length(); i++) {
                            JSONObject review = reviewList.getJSONObject(i);

                            String reviewText = review.optString("review", "");
                            float ratingFloat = (float) review.optDouble("rating", 0);
                            int rating = Math.round(ratingFloat);
                            String reviewerUsername = review.optString("username", "Unknown");
                            long reviewId = review.optLong("id", -1);

                            JSONObject album = review.optJSONObject("album");
                            String albumTitle = "Unknown Album";
                            String artistName = "Unknown Artist";

                            if (album != null) {
                                albumTitle = album.optString("title", albumTitle);
                                artistName = album.optString("artist", artistName);
                            }

                            addReviewToFeed(reviewerUsername, albumTitle, artistName, rating, reviewText, reviewId);
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Feed parsing failed", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Failed to fetch feed", Toast.LENGTH_SHORT).show();
                });

        queue.add(request);
    }

    private void addReviewToFeed(String username, String album, String artist, int rating, String body, long reviewId) {
        View card = getLayoutInflater().inflate(R.layout.review_card, reviewContainer, false);

        ((TextView) card.findViewById(R.id.review_username)).setText(username);
        ((TextView) card.findViewById(R.id.review_album)).setText(album + " / " + artist);
        ((TextView) card.findViewById(R.id.review_rating)).setText("★".repeat(rating) + "☆".repeat(5 - rating));
        ((TextView) card.findViewById(R.id.review_body)).setText(body);

        SharedPreferences prefs = getSharedPreferences("MusicMinglePrefs", MODE_PRIVATE);
        String loggedInUser = prefs.getString("loggedInUser", null);

        TextView likeBtn = card.findViewById(R.id.like_button);
        TextView likeCount = card.findViewById(R.id.like_count);
        final boolean[] liked = {false};

        likeBtn.setOnClickListener(v -> {
            if (!liked[0]) {
                sendLikeRequest(loggedInUser, reviewId);
                liked[0] = true;
                likeBtn.setText("♥ Liked");
            } else {
                sendUnlikeRequest(loggedInUser, reviewId);
                liked[0] = false;
                likeBtn.setText("♡ Like");
            }
        });

        card.setOnClickListener(v -> {
            Intent intent = new Intent(MainFeedActivity.this, SingleReviewActivity.class);
            intent.putExtra("username", username);
            intent.putExtra("album", album);
            intent.putExtra("artist", artist);
            intent.putExtra("rating", rating);
            intent.putExtra("body", body);
            intent.putExtra("reviewId", reviewId);
            intent.putExtra("liked", liked[0]);
            startActivity(intent);
        });

        reviewContainer.addView(card);
    }

    private void sendLikeRequest(String username, long reviewId) {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/users/" + username + "/reviews/like";
        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject body = new JSONObject();
        try {
            body.put("id", reviewId);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, body,
                response -> {},
                error -> error.printStackTrace());

        queue.add(request);
    }

    private void sendUnlikeRequest(String username, long reviewId) {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/users/" + username + "/reviews/like";
        RequestQueue queue = Volley.newRequestQueue(this);

        JSONObject body = new JSONObject();
        try {
            body.put("id", reviewId);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.DELETE, url, body,
                response -> {},
                error -> error.printStackTrace());

        queue.add(request);
    }
}
