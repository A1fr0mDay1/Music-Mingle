package com.example.musicmingle;

import android.os.Bundle;
import android.util.Log;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class AddItemToListActivity extends AppCompatActivity {

    Spinner itemSpinner;
    EditText noteInput;
    Button submitButton;
    long listId;

    JSONArray albumList = new JSONArray(); // Store full album objects
    ArrayAdapter<String> albumAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_item_to_list);

        itemSpinner = findViewById(R.id.item_spinner);
        noteInput = findViewById(R.id.note_input);
        submitButton = findViewById(R.id.submit_item_button);

        listId = getIntent().getLongExtra("listId", -1);
        if (listId == -1) {
            Toast.makeText(this, "Invalid list ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Set up adapter for the dropdown
        albumAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item);
        albumAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        itemSpinner.setAdapter(albumAdapter);

        fetchAlbums();

        submitButton.setOnClickListener(v -> addItemToList());
    }

    private void fetchAlbums() {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/albumInfoes";

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d("ADD_ITEM", "Album fetch success. Count: " + response.length());
                    albumList = response;
                    albumAdapter.clear();

                    for (int i = 0; i < response.length(); i++) {
                        JSONObject album = response.optJSONObject(i);
                        if (album != null) {
                            String title = album.optString("title", "Unknown");
                            String artist = album.optString("artist", "Unknown");
                            albumAdapter.add(title + " — " + artist);
                        }
                    }

                    albumAdapter.notifyDataSetChanged();
                },
                error -> {
                    Log.e("ADD_ITEM", "Album fetch failed", error);
                    Toast.makeText(this, "Failed to load albums", Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(this).add(request);
    }

    private void addItemToList() {
        int index = itemSpinner.getSelectedItemPosition();
        String note = noteInput.getText().toString().trim();

        if (index < 0 || index >= albumList.length()) {
            Toast.makeText(this, "No album selected", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            JSONObject selectedAlbum = albumList.getJSONObject(index);
            int albumId = selectedAlbum.getInt("id");

            JSONObject container = new JSONObject();
            container.put("attributionType", "ALBUM");
            container.put("attribution", note);

            JSONObject albumObj = new JSONObject();
            albumObj.put("id", albumId);

            // 🔧 This is the critical fix — backend expects "albumInfo"
            container.put("albumInfo", albumObj);

            String url = "http://coms-3090-021.class.las.iastate.edu:8080/lists/add?id=" + listId;
            Log.d("ADD_ITEM", "PUT " + url + " with body: " + container.toString());

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.PUT,
                    url,
                    container,
                    response -> {
                        Toast.makeText(this, "Item added!", Toast.LENGTH_SHORT).show();
                        finish();
                    },
                    error -> {
                        Toast.makeText(this, "Error adding item", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                        if (error.networkResponse != null && error.networkResponse.data != null) {
                            String errMsg = new String(error.networkResponse.data);
                            Log.e("ADD_ITEM", "Server error response: " + errMsg);
                        }
                    });

            Volley.newRequestQueue(this).add(request);

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Invalid album selection", Toast.LENGTH_SHORT).show();
        }
    }
}
