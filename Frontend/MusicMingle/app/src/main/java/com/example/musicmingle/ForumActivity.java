package com.example.musicmingle;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ForumActivity extends AppCompatActivity implements ForumListener {

    private ForumWebSocketManager webSocketManager;
    private RecyclerView recyclerView;
    private ForumCategoryAdapter adapter;
    private List<ForumCategory> categories = new ArrayList<>();
    private String username;
    private String entryType = "BROWSE"; // default

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forum);
        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        username = getIntent().getStringExtra("USERNAME");
        if (getIntent().hasExtra("ENTRY_TYPE")) {
            entryType = getIntent().getStringExtra("ENTRY_TYPE");
        }

        recyclerView = findViewById(R.id.categoryRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ForumCategoryAdapter(categories, category -> {
            Intent intent = new Intent(ForumActivity.this, ForumThreadActivity.class);
            intent.putExtra("CATEGORY_ID", String.valueOf(category.getId()));
            intent.putExtra("CATEGORY_NAME", category.getName());
            intent.putExtra("USERNAME", username);
            intent.putExtra("ENTRY_TYPE", entryType);
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);

        webSocketManager = new ForumWebSocketManager(username, this);
        webSocketManager.connect();
    }

    @Override
    public void onMessageReceived(String message) {
        runOnUiThread(() -> {
            try {
                JSONObject json = new JSONObject(message);
                String type = json.getString("type");

                if (type.equals("CATEGORIES_DATA")) {
                    JSONObject data = json.getJSONObject("data");
                    JSONArray cats = new JSONArray(data.getString("categories"));
                    categories.clear();
                    for (int i = 0; i < cats.length(); i++) {
                        JSONObject obj = cats.getJSONObject(i);
                        ForumCategory cat = new ForumCategory(
                                obj.getLong("id"),
                                obj.getString("name"),
                                obj.getString("description")
                        );
                        categories.add(cat);
                    }
                    adapter.notifyDataSetChanged();
                } else if (type.equals("NEW_THREAD_CREATED")) {
                    JSONObject data = json.getJSONObject("data");
                    String categoryId = data.getString("categoryId");
                    if (categories != null && !categories.isEmpty()) {
                        Log.d("ForumActivity", "Thread created under categoryId: " + categoryId);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Error parsing message", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onError(String error) {
        runOnUiThread(() -> Toast.makeText(this, "WebSocket Error: " + error, Toast.LENGTH_SHORT).show());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (webSocketManager != null) {
            webSocketManager.disconnect();
        }
    }
}