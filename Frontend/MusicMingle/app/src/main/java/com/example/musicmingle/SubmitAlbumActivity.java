package com.example.musicmingle;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;
import org.json.JSONObject;

public class SubmitAlbumActivity extends AppCompatActivity {

    private EditText titleInput, artistInput, releaseYearInput, genreInput;
    private Button submitAlbumButton, backButton;
    private static final String API_URL = "http://coms-3090-021.class.las.iastate.edu:8080/albums";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_submit_album);

        titleInput = findViewById(R.id.album_title_input);
        artistInput = findViewById(R.id.album_artist_input);
        releaseYearInput = findViewById(R.id.album_year_input);
        genreInput = findViewById(R.id.album_genre_input);
        submitAlbumButton = findViewById(R.id.submit_album_btn);
        backButton = findViewById(R.id.back_btn);

        submitAlbumButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitAlbum();
            }
        });

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void submitAlbum() {
        String title = titleInput.getText().toString().trim();
        String artist = artistInput.getText().toString().trim();
        String releaseYear = releaseYearInput.getText().toString().trim();
        String genre = genreInput.getText().toString().trim();

        if (title.isEmpty() || artist.isEmpty() || releaseYear.isEmpty() || genre.isEmpty()) {
            Toast.makeText(this, "All fields must be filled", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            JSONObject albumJson = new JSONObject();
            albumJson.put("title", title);
            albumJson.put("artist", artist);
            albumJson.put("releaseYear", Integer.parseInt(releaseYear));
            albumJson.put("genre", genre);

            RequestQueue queue = Volley.newRequestQueue(this);
            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, API_URL, albumJson,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            Toast.makeText(SubmitAlbumActivity.this, "Album Submitted!", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            String errorMessage = error.getMessage();
                            if (error.networkResponse != null && error.networkResponse.data != null) {
                                errorMessage = new String(error.networkResponse.data);
                            }
                            Toast.makeText(SubmitAlbumActivity.this, "Submission Failed: " + errorMessage, Toast.LENGTH_LONG).show();
                        }
                    });

            queue.add(request);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
