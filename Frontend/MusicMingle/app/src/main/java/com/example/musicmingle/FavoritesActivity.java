package com.example.musicmingle;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class FavoritesActivity extends AppCompatActivity {

    private RecyclerView favoritesRecyclerView;
    private FavoriteTrackAdapter adapter;
    private List<FavoriteTrack> favoriteTracks = new ArrayList<>();
    private Button backToPreviewButton;
    private String userId;
    private static final String BACKEND_URL = "http://coms-3090-021.class.las.iastate.edu:8080/api/favorites";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        Toolbar toolbar = findViewById(R.id.toolbar_favorites);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        favoritesRecyclerView = findViewById(R.id.favoritesRecyclerView);
        favoritesRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        userId = getIntent().getStringExtra("userId"); // get user id
        if (userId == null) {
            Toast.makeText(this, "Error: User ID not provided.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        favoriteTracks = new ArrayList<>();
        adapter = new FavoriteTrackAdapter(favoriteTracks, this::removeFavorite);
        favoritesRecyclerView.setAdapter(adapter);

        loadFavoriteTracks(userId);

        backToPreviewButton = findViewById(R.id.backToPreviewButton);
        backToPreviewButton.setOnClickListener(v -> finish());
    }

    private void loadFavoriteTracks(String userId) {
        String url = BACKEND_URL + "/" + userId;

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    favoriteTracks.clear();
                    try {
                        Gson gson = new Gson();
                        Type type = new TypeToken<List<FavoriteTrack>>() {}.getType();
                        List<FavoriteTrack> loadedTracks = gson.fromJson(response.toString(), type);
                        if (loadedTracks != null) {
                            favoriteTracks.addAll(loadedTracks);
                        }
                        adapter.notifyDataSetChanged();
                    } catch (Exception e) {
                        Log.e("FavoritesActivity", "Error parsing favorites: " + e.getMessage());
                        Toast.makeText(FavoritesActivity.this, "Error loading favorites", Toast.LENGTH_SHORT).show();
                    }
                }, error -> {
            Log.e("FavoritesActivity", "Error fetching favorites: " + error.toString());
            Toast.makeText(FavoritesActivity.this, "Failed to load favorites", Toast.LENGTH_SHORT).show();
        });
        Volley.newRequestQueue(this).add(jsonArrayRequest);
    }

    private void removeFavorite(String trackId) {
        String url = BACKEND_URL + "/" + userId + "/remove/" + trackId;

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.DELETE, url, null,
                response -> {
                    Toast.makeText(FavoritesActivity.this, "Favorite deleted successfully", Toast.LENGTH_SHORT).show();

                    // remove item from list & update
                    for (int i = 0; i < favoriteTracks.size(); i++) {
                        if (favoriteTracks.get(i).getTrackId().equals(trackId)) {
                            favoriteTracks.remove(i);
                            adapter.notifyItemRemoved(i);
                            break;
                        }
                    }
                }, error -> {
            Log.e("FavoritesActivity", "Error deleting favorite: " + error.toString());
            Toast.makeText(FavoritesActivity.this, "Failed to delete favorite", Toast.LENGTH_SHORT).show();
        });
        Volley.newRequestQueue(this).add(jsonObjectRequest);
    }

    private static class FavoriteTrackAdapter extends RecyclerView.Adapter<FavoriteTrackAdapter.ViewHolder> {
        private List<FavoriteTrack> tracks;
        private final OnRemoveClickListener removeClickListener;

        public interface OnRemoveClickListener {
            void onRemoveClick(String trackId);
        }

        public FavoriteTrackAdapter(List<FavoriteTrack> tracks, OnRemoveClickListener listener) {
            this.tracks = tracks;
            this.removeClickListener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_favorite_track, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            FavoriteTrack track = tracks.get(position);
            holder.titleTextView.setText(track.getTitle());
            holder.artistTextView.setText(track.getArtist());
            Glide.with(holder.itemView.getContext())
                    .load(track.getAlbumCover())
                    .into(holder.coverImageView);

            holder.deleteButton.setOnClickListener(v -> {
                if (removeClickListener != null) {
                    removeClickListener.onRemoveClick(track.getTrackId());
                }
            });
        }

        @Override
        public int getItemCount() {
            return tracks.size();
        }

        public static class ViewHolder extends RecyclerView.ViewHolder {
            TextView titleTextView;
            TextView artistTextView;
            ImageView coverImageView;
            TextView deleteButton;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                titleTextView = itemView.findViewById(R.id.favoriteTrackTitle);
                artistTextView = itemView.findViewById(R.id.favoriteTrackArtist);
                coverImageView = itemView.findViewById(R.id.albumCover);
                deleteButton = itemView.findViewById(R.id.deleteButton);
            }
        }
    }
}