package com.example.musicmingle;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

public class PostReviewActivity extends AppCompatActivity {

    private EditText reviewText, albumArtist, albumTitle, albumYear;
    private RatingBar ratingBar;
    private Button submitReviewBtn;
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_review);

        reviewText = findViewById(R.id.review_text);
        albumArtist = findViewById(R.id.album_artist_text);
        albumTitle = findViewById(R.id.album_title_text);
        albumYear = findViewById(R.id.album_year_text);
        ratingBar = findViewById(R.id.rating_bar);
        submitReviewBtn = findViewById(R.id.submit_review_btn);

        username = getSharedPreferences("MusicMinglePrefs", MODE_PRIVATE)
                .getString("loggedInUser", "guest");

        submitReviewBtn.setOnClickListener(v -> submitReview());
        findViewById(R.id.back_btn).setOnClickListener(v -> finish());
    }

    private void submitReview() {
        Float rating = ratingBar.getRating();
        String review = reviewText.getText().toString();
        String artist = albumArtist.getText().toString();
        String title = albumTitle.getText().toString();
        int year = Integer.parseInt(albumYear.getText().toString());

        if (rating == 0 || review.isEmpty() || artist.isEmpty() || title.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        // First, get the album info to include
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/albums/artist/" + artist;

        JsonArrayRequest albumRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject album = response.getJSONObject(i);
                            if (album.getString("title").equals(title)) {
                                sendReview(rating, review, album);
                                return;
                            }
                        }
                        Toast.makeText(this, "Album not found.", Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Failed to find album.", Toast.LENGTH_SHORT).show()
        );

        Volley.newRequestQueue(this).add(albumRequest);
    }

    private void sendReview(Float rating, String review, JSONObject album) {
        try {
            JSONObject reviewData = new JSONObject();
            reviewData.put("username", username);
            reviewData.put("rating", rating);
            reviewData.put("review", review);
            reviewData.put("album", album);

            String postUrl = "http://coms-3090-021.class.las.iastate.edu:8080/reviews/object";

            JsonObjectRequest postRequest = new JsonObjectRequest(Request.Method.POST, postUrl, reviewData,
                    response -> Toast.makeText(this, "Review posted!", Toast.LENGTH_SHORT).show(),
                    error -> Toast.makeText(this, "Error submitting review", Toast.LENGTH_SHORT).show());

            Volley.newRequestQueue(this).add(postRequest);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
