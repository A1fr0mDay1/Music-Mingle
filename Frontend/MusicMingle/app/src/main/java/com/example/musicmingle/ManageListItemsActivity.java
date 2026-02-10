package com.example.musicmingle;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

public class ManageListItemsActivity extends AppCompatActivity {

    private LinearLayout listContainer;
    private Button addItemButton;
    private long listId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_list_items);

        listContainer = findViewById(R.id.list_container);
        addItemButton = findViewById(R.id.addItemButton);
        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        listId = getIntent().getLongExtra("listId", -1);
        if (listId == -1) {
            Toast.makeText(this, "List not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        addItemButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddItemToListActivity.class);
            intent.putExtra("listId", listId);
            startActivity(intent);
        });

        fetchItems();
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchItems(); // Refresh on return
    }

    private void fetchItems() {
        listContainer.removeAllViews();

        String url = "http://coms-3090-021.class.las.iastate.edu:8080/lists/id/" + listId;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    String listTitle = response.optString("listTitle", "[Untitled]");
                    setTitle("Editing: " + listTitle);

                    JSONArray containers = response.optJSONArray("contents");
                    if (containers != null) {
                        Log.d("MANAGE_ITEMS", "Loaded " + containers.length() + " items from contents array.");
                        for (int i = 0; i < containers.length(); i++) {
                            JSONObject item = containers.optJSONObject(i);
                            if (item != null) addItemView(item);
                        }
                    } else {
                        Log.d("MANAGE_ITEMS", "No contents found in list response");
                    }
                },
                error -> {
                    Toast.makeText(this, "Error loading items", Toast.LENGTH_SHORT).show();
                    error.printStackTrace();
                }
        );

        Volley.newRequestQueue(this).add(request);
    }

    private void addItemView(JSONObject container) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_manage_list, listContainer, false);

        TextView label = view.findViewById(R.id.item_label);
        TextView note = view.findViewById(R.id.item_note);
        Button deleteBtn = view.findViewById(R.id.delete_item_btn);

        String type = container.optString("attributionType");
        String display = "Unknown";

        if (type.equals("ALBUM")) {
            JSONObject album = container.optJSONObject("albumInfo");
            display = "Album: " + (album != null ? album.optString("title", "unknown") : "unknown");
        } else if (type.equals("SONG")) {
            JSONObject song = container.optJSONObject("song");
            display = "Song: " + (song != null ? song.optString("title", "unknown") : "unknown");
        } else if (type.equals("REVIEW")) {
            JSONObject review = container.optJSONObject("review");
            display = "Review ID: " + (review != null ? review.optInt("id", -1) : -1);
        } else if (type.equals("USER")) {
            JSONObject user = container.optJSONObject("userInfo");
            display = "User: " + (user != null ? user.optString("username", "unknown") : "unknown");
        }

        label.setText(display);
        note.setText(container.optString("attribution"));

        deleteBtn.setOnClickListener(v -> removeItem(container, view));
        listContainer.addView(view);
    }

    private void removeItem(JSONObject container, View itemView) {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/lists/remove?id=" + listId;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                container,
                response -> {
                    Toast.makeText(this, "Item removed", Toast.LENGTH_SHORT).show();
                    listContainer.removeView(itemView);
                },
                error -> {
                    Toast.makeText(this, "Error removing item", Toast.LENGTH_SHORT).show();
                    error.printStackTrace();
                }
        );

        Volley.newRequestQueue(this).add(request);
    }
}
