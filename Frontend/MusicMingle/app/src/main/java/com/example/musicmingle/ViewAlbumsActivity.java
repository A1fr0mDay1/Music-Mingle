package com.example.musicmingle;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;

public class ViewAlbumsActivity extends AppCompatActivity {

    private ListView albumsListView;
    private ArrayList<String> albumTitles;
    private ArrayList<JSONObject> albumDetails;
    private Button backButton;
    private static final String API_URL = "http://coms-3090-021.class.las.iastate.edu:8080/albums";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_albums);
        backButton = findViewById(R.id.back_btn);

        albumsListView = findViewById(R.id.albums_list);
        albumTitles = new ArrayList<>();
        albumDetails = new ArrayList<>();

        fetchAlbums();

        albumsListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                try {
                    JSONObject album = albumDetails.get(position);
                    String details = "Artist: " + album.getString("artist") + "\n"
                            + "Year: " + album.getInt("releaseYear") + "\n"
                            + "Genre: " + album.getString("genre");
                    Toast.makeText(ViewAlbumsActivity.this, details, Toast.LENGTH_LONG).show();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });

        albumsListView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                showEditDeleteDialog(position);
                return true;
            }
        });

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void fetchAlbums() {
        RequestQueue queue = Volley.newRequestQueue(this);
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, API_URL, null,
                response -> {
                    try {
                        albumTitles.clear();
                        albumDetails.clear();
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject album = response.getJSONObject(i);
                            albumTitles.add(album.getString("title"));
                            albumDetails.add(album);
                        }
                        albumsListView.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, albumTitles));
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Failed to load albums", Toast.LENGTH_SHORT).show());
        queue.add(request);
    }

    private void deleteAlbum(int albumId, int position) {
        String deleteUrl = API_URL + "/" + albumId;
        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest deleteRequest = new StringRequest(Request.Method.DELETE, deleteUrl,
                response -> {
                    albumTitles.remove(position);
                    albumDetails.remove(position);
                    ((ArrayAdapter) albumsListView.getAdapter()).notifyDataSetChanged();
                    Toast.makeText(this, "Album deleted successfully", Toast.LENGTH_SHORT).show();
                },
                error -> Toast.makeText(this, "Failed to delete album", Toast.LENGTH_SHORT).show());

        queue.add(deleteRequest);
    }

    private void showEditDeleteDialog(int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit or Delete Album");
        builder.setMessage("Would you like to edit or delete this album?");

        builder.setPositiveButton("Edit", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                editAlbum(position);
            }
        });

        builder.setNegativeButton("Delete", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                try {
                    int albumId = albumDetails.get(position).getInt("id");
                    deleteAlbum(albumId, position);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });

        builder.setNeutralButton("Cancel", null);
        builder.show();
    }

    private void editAlbum(int position) {
        JSONObject album = albumDetails.get(position);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Album");

        View view = getLayoutInflater().inflate(R.layout.dialog_edit_album, null);
        EditText titleInput = view.findViewById(R.id.edit_album_title);
        EditText artistInput = view.findViewById(R.id.edit_album_artist);
        EditText yearInput = view.findViewById(R.id.edit_album_year);
        EditText genreInput = view.findViewById(R.id.edit_album_genre);

        try {
            titleInput.setText(album.getString("title"));
            artistInput.setText(album.getString("artist"));
            yearInput.setText(String.valueOf(album.getInt("releaseYear")));
            genreInput.setText(album.getString("genre"));
        } catch (JSONException e) {
            e.printStackTrace();
        }

        builder.setView(view);
        builder.setPositiveButton("Save", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                try {
                    int albumId = album.getInt("id");
                    String updatedTitle = titleInput.getText().toString();
                    String updatedArtist = artistInput.getText().toString();
                    int updatedYear = Integer.parseInt(yearInput.getText().toString());
                    String updatedGenre = genreInput.getText().toString();

                    updateAlbum(albumId, updatedTitle, updatedArtist, updatedYear, updatedGenre);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void updateAlbum(int albumId, String title, String artist, int year, String genre) {
        String updateUrl = API_URL + "/" + albumId;
        RequestQueue queue = Volley.newRequestQueue(this);

        try {
            JSONObject requestBody = new JSONObject();
            requestBody.put("title", title);
            requestBody.put("artist", artist);
            requestBody.put("releaseYear", year);
            requestBody.put("genre", genre);

            JsonObjectRequest updateRequest = new JsonObjectRequest(Request.Method.PUT, updateUrl, requestBody,
                    response -> {
                        fetchAlbums(); // Refresh list after update
                        Toast.makeText(this, "Album updated successfully", Toast.LENGTH_SHORT).show();
                    },
                    error -> {
                        Toast.makeText(this, "Failed to update album", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    });

            queue.add(updateRequest);
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error forming JSON data", Toast.LENGTH_SHORT).show();
        }
    }

}
