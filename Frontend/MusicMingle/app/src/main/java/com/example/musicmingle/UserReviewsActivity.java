package com.example.musicmingle;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class UserReviewsActivity extends AppCompatActivity {

    private LinearLayout reviewsContainer;
    private static final String BASE_URL = "http://coms-3090-021.class.las.iastate.edu:8080/users/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_reviews);

        reviewsContainer = findViewById(R.id.reviews_container);
        findViewById(R.id.back_button).setOnClickListener(v -> finish());


        String username = getIntent().getStringExtra("username");
        if (username == null) {
            SharedPreferences prefs = getSharedPreferences("MusicMinglePrefs", MODE_PRIVATE);
            username = prefs.getString("loggedInUser", null);
        }

        if (username != null) {
            loadReviews(username);
        } else {
            Toast.makeText(this, "Could not find user info", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void loadReviews(String username) {
        String url = BASE_URL + username;
        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject userObj = new JSONObject(response);
                        JSONArray reviews = userObj.getJSONArray("reviews");
                        for (int i = 0; i < reviews.length(); i++) {
                            JSONObject review = reviews.getJSONObject(i);
                            addReviewView(review);
                        }
                    } catch (JSONException e) {
                        Toast.makeText(this, "Error parsing review data", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Failed to load reviews", Toast.LENGTH_SHORT).show());

        queue.add(request);
    }

    private void addReviewView(JSONObject review) throws JSONException {
        JSONObject album = review.getJSONObject("album");
        String title = album.optString("title", "Unknown Album");
        String artist = album.optString("artist", "Unknown Artist");
        int rating = review.optInt("rating", 0);
        String body = review.optString("review", "");

        TextView reviewText = new TextView(this);
        reviewText.setText("🎵 " + title + " by " + artist + "\n"
                + "★".repeat(rating) + "☆".repeat(5 - rating) + "\n"
                + body + "\n");
        reviewText.setTextSize(16);
        reviewText.setPadding(0, 16, 0, 16);

        reviewsContainer.addView(reviewText);
    }

}