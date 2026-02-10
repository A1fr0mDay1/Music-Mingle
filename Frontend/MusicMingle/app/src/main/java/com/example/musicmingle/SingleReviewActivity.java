package com.example.musicmingle;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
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

public class SingleReviewActivity extends AppCompatActivity {

    private TextView usernameView, albumView, ratingView, bodyView, likeButton;
    private boolean liked = false;
    private long reviewId;
    private String loggedInUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_single_review);

        usernameView = findViewById(R.id.review_username);
        albumView = findViewById(R.id.review_album);
        ratingView = findViewById(R.id.review_rating);
        bodyView = findViewById(R.id.review_body);
        likeButton = findViewById(R.id.like_button);
        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        SharedPreferences prefs = getSharedPreferences("MusicMinglePrefs", MODE_PRIVATE);
        loggedInUser = prefs.getString("loggedInUser", null);

        Intent intent = getIntent();
        String username = intent.getStringExtra("username");
        String album = intent.getStringExtra("album");
        String artist = intent.getStringExtra("artist");
        int rating = intent.getIntExtra("rating", 0);
        String body = intent.getStringExtra("body");
        reviewId = intent.getLongExtra("reviewId", -1);
        liked = intent.getBooleanExtra("liked", false);
        likeButton.setText(liked ? "♥ Liked" : "♡ Like");



        usernameView.setText(username);
        albumView.setText(album + " / " + artist);
        ratingView.setText("★".repeat(rating) + "☆".repeat(5 - rating));
        bodyView.setText(body);

        usernameView.setOnClickListener(v -> {
            Intent profileIntent = new Intent(SingleReviewActivity.this, ProfileActivity.class);
            profileIntent.putExtra("username", username);
            startActivity(profileIntent);
        });

        likeButton.setOnClickListener(v -> {
            if (!liked) {
                sendLikeRequest();
                liked = true;
                likeButton.setText("♥ Liked");
            } else {
                sendUnlikeRequest();
                liked = false;
                likeButton.setText("♡ Like");
            }
        });

        checkIfAlreadyLiked();
    }

    private void checkIfAlreadyLiked() {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/users/" + loggedInUser;
        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray likedReviews = response.optJSONArray("likedReviews");
                        if (likedReviews != null) {
                            for (int i = 0; i < likedReviews.length(); i++) {
                                if (likedReviews.getLong(i) == reviewId) {
                                    liked = true;
                                    likeButton.setText("♥ Liked");
                                    break;
                                }
                            }
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> error.printStackTrace()
        );

        queue.add(request);
    }

    private void sendLikeRequest() {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/users/" + loggedInUser + "/reviews/like";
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

    private void sendUnlikeRequest() {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/users/" + loggedInUser + "/reviews/like";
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