package com.example.musicmingle;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class ForumThreadActivity extends AppCompatActivity implements ForumListener {

    private RecyclerView threadRecyclerView;
    private ForumAdapter forumAdapter;
    private ArrayList<ForumThread> threadList = new ArrayList<>();
    private ForumWebSocketManager socketManager;
    private String categoryId;
    private EditText threadInput;
    private ImageButton createThreadBtn;
    private String currentUsername;
    private String entryType = "BROWSE";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forum_thread);

        categoryId = getIntent().getStringExtra("CATEGORY_ID");
        currentUsername = getIntent().getStringExtra("USERNAME");
        if (getIntent().hasExtra("ENTRY_TYPE")) {
            entryType = getIntent().getStringExtra("ENTRY_TYPE");
        }

        threadRecyclerView = findViewById(R.id.threadRecyclerView);
        threadInput = findViewById(R.id.threadInput);
        createThreadBtn = findViewById(R.id.createThreadBtn);

        forumAdapter = new ForumAdapter(threadList, this::openThread);
        threadRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        threadRecyclerView.setAdapter(forumAdapter);

        socketManager = new ForumWebSocketManager(currentUsername, this);
        socketManager.connect();

        createThreadBtn.setOnClickListener(v -> {
            String title = threadInput.getText().toString().trim();
            if (!title.isEmpty()) {
                sendCreateThreadRequest(title);
            }
        });

        if ("BROWSE".equals(entryType)) {
            threadInput.setVisibility(View.GONE);
            createThreadBtn.setVisibility(View.GONE);
        }

        fetchThreads();
    }

    private void fetchThreads() {
        JSONObject request = new JSONObject();
        try {
            request.put("type", "GET_THREADS");
            JSONObject data = new JSONObject();
            data.put("categoryId", categoryId);
            request.put("data", data);
            socketManager.sendMessage(request.toString());
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void sendCreateThreadRequest(String title) {
        JSONObject request = new JSONObject();
        try {
            request.put("type", "NEW_THREAD");
            JSONObject data = new JSONObject();
            data.put("categoryId", categoryId);
            data.put("title", title);
            data.put("content", "Initial post");
            request.put("data", data);
            socketManager.sendMessage(request.toString());
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void handleSocketMessage(String message) {
        runOnUiThread(() -> {
            try {
                JSONObject json = new JSONObject(message);
                String type = json.getString("type");
                JSONObject data = json.getJSONObject("data");

                if (type.equals("THREADS_DATA")) {
                    threadList.clear();
                    JSONArray threadsArray = new JSONArray(data.getString("threads"));
                    for (int i = 0; i < threadsArray.length(); i++) {
                        JSONObject threadJson = threadsArray.getJSONObject(i);
                        ForumThread thread = new ForumThread(
                                threadJson.getLong("id"),
                                threadJson.getString("title"),
                                threadJson.getString("createdBy"),
                                threadJson.getString("createdAt")
                        );
                        threadList.add(thread);
                    }
                    forumAdapter.notifyDataSetChanged();
                } else if (type.equals("NEW_THREAD_CREATED")) {
                    JSONObject threadJson = new JSONObject(data.getString("thread"));
                    ForumThread thread = new ForumThread(
                            threadJson.getLong("id"),
                            threadJson.getString("title"),
                            threadJson.getString("createdBy"),
                            threadJson.getString("createdAt")
                    );
                    threadList.add(0, thread);
                    forumAdapter.notifyItemInserted(0);
                    threadInput.setText("");
                }
            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(this, "Error parsing thread message", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openThread(ForumThread thread) {
        Intent intent = new Intent(this, ForumPostActivity.class);
        intent.putExtra("THREAD_ID", String.valueOf(thread.getId()));
        intent.putExtra("USERNAME", currentUsername);
        startActivity(intent);
    }

    @Override
    public void onMessageReceived(String message) {
        handleSocketMessage(message);
    }

    @Override
    public void onError(String error) {
        runOnUiThread(() -> Toast.makeText(this, "WebSocket Error: " + error, Toast.LENGTH_SHORT).show());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        socketManager.disconnect();
    }
}