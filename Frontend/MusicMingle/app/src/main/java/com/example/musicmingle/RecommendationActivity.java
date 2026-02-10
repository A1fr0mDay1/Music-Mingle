package com.example.musicmingle;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.example.musicmingle.RecommendedAlbum;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

// displays recommended albums for a user & fetches album data from backend api & displays it in a recycler view.
public class RecommendationActivity extends AppCompatActivity {

    private RecyclerView recommendationRecyclerView;
    private RecommendedAlbumAdapter adapter;
    private List<RecommendedAlbum> recommendedAlbums = new ArrayList<>();
    private Button backToHomeBtn;
    private String userId, username;

    private static final String BACKEND_URL = "http://coms-3090-021.class.las.iastate.edu:8080/recommendations"; // api endpoint

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recommendation);

        // toolbar with back navigation
        Toolbar toolbar = findViewById(R.id.toolbar_recommmendation);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        // recommendation recycler view
        recommendationRecyclerView = findViewById(R.id.recommendationRecyclerView);
        recommendationRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        userId = getIntent().getStringExtra("userId"); // get user id
        username = getIntent().getStringExtra("username");
        if (userId == null) {
            Toast.makeText(this, "Error: User ID not provided.", Toast.LENGTH_SHORT).show();
            finish(); // exits activity if no userId is passed
            return;
        }

        // initialize adapter with empty album list & set to recycler view
        adapter = new RecommendedAlbumAdapter(recommendedAlbums);
        recommendationRecyclerView.setAdapter(adapter);

        // load album recommendations from backend
        loadRecommendedAlbums(userId);

        // back to home btn
        backToHomeBtn = findViewById(R.id.backToHomeBtn);
        backToHomeBtn.setOnClickListener(v -> finish());
    }

    // fetches a list of recommended albums for user using GET request with userId as a query param
    private void loadRecommendedAlbums(String userId) {
        String url = BACKEND_URL + "?username=" + username; // use query param

        // Request to get JSON array from backend
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    recommendedAlbums.clear(); // clear prev data

                    try {
                        // parse JSON response using Gson into list of recommended album
                        Gson gson = new Gson();
                        Type type = new TypeToken<List<RecommendedAlbum>>() {}.getType();
                        List<RecommendedAlbum> loadedAlbums = gson.fromJson(response.toString(), type);

                        // add to list & notify adapter if not null
                        if (loadedAlbums != null) {
                            recommendedAlbums.addAll(loadedAlbums);
                        }

                        adapter.notifyDataSetChanged(); // refresh UI

                    } catch (Exception e) {
                        Log.e("RecommendationActivity", "Error parsing albums: " + e.getMessage());
                        Toast.makeText(RecommendationActivity.this, "Error loading recommendations", Toast.LENGTH_SHORT).show();
                    }
                }, error -> {
            Log.e("RecommendationActivity", "Error fetching recommendations: " + error.toString());
            Toast.makeText(RecommendationActivity.this, "Failed to load recommendations", Toast.LENGTH_SHORT).show();
        });

        // add request to the volley request queue
        Volley.newRequestQueue(this).add(jsonArrayRequest);
    }
}