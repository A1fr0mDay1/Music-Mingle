package com.example.musicmingle;

import android.os.Bundle;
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

public class ForumPostActivity extends AppCompatActivity implements ForumListener {

    private String threadId, username;
    private ForumWebSocketManager socketManager;
    private RecyclerView postRecycler;
    private ForumPostAdapter postAdapter;
    private ArrayList<ForumPost> postList = new ArrayList<>();

    private EditText postInput;
    private ImageButton sendBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forum_post);

        threadId = getIntent().getStringExtra("THREAD_ID");
        username = getIntent().getStringExtra("USERNAME");

        postRecycler = findViewById(R.id.postRecyclerView);
        postInput = findViewById(R.id.postInput);
        sendBtn = findViewById(R.id.sendBtn);

        postAdapter = new ForumPostAdapter(postList, username, this::onEditPost, this::onDeletePost);
        postRecycler.setLayoutManager(new LinearLayoutManager(this));
        postRecycler.setAdapter(postAdapter);

        socketManager = new ForumWebSocketManager(username, this);
        socketManager.connect();

        sendBtn.setOnClickListener(v -> sendNewPost());
        fetchPosts();
    }

    private void fetchPosts() {
        try {
            JSONObject msg = new JSONObject();
            msg.put("type", "GET_POSTS");

            JSONObject data = new JSONObject();
            data.put("threadId", threadId);

            msg.put("data", data);
            socketManager.sendMessage(msg.toString());
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void sendNewPost() {
        String content = postInput.getText().toString().trim();
        if (content.isEmpty()) return;

        try {
            JSONObject msg = new JSONObject();
            msg.put("type", "NEW_POST");

            JSONObject data = new JSONObject();
            data.put("threadId", threadId);
            data.put("content", content);

            msg.put("data", data);
            socketManager.sendMessage(msg.toString());

            postInput.setText("");
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void onEditPost(ForumPost post, String newContent) {
        try {
            JSONObject msg = new JSONObject();
            msg.put("type", "EDIT_POST");

            JSONObject data = new JSONObject();
            data.put("postId", post.getId());
            data.put("content", newContent);

            msg.put("data", data);
            socketManager.sendMessage(msg.toString());
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void onDeletePost(ForumPost post) {
        try {
            JSONObject msg = new JSONObject();
            msg.put("type", "DELETE_POST");

            JSONObject data = new JSONObject();
            data.put("postId", post.getId());

            msg.put("data", data);
            socketManager.sendMessage(msg.toString());
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void handleSocketMessage(String text) {
        runOnUiThread(() -> {
            try {
                JSONObject msg = new JSONObject(text);
                String type = msg.getString("type");
                JSONObject data = msg.getJSONObject("data");

                switch (type) {
                    case "POSTS_DATA":
                        JSONArray postsJson = new JSONArray(data.getString("posts"));
                        postList.clear();
                        for (int i = 0; i < postsJson.length(); i++) {
                            JSONObject postJson = postsJson.getJSONObject(i);
                            ForumPost post = ForumPost.fromJson(postJson);
                            postList.add(post);
                        }
                        postAdapter.notifyDataSetChanged();
                        break;

                    case "NEW_POST_CREATED":
                        ForumPost newPost = ForumPost.fromJson(new JSONObject(data.getString("post")));
                        postList.add(newPost);
                        postAdapter.notifyItemInserted(postList.size() - 1);
                        break;

                    case "POST_EDITED":
                        ForumPost editedPost = ForumPost.fromJson(new JSONObject(data.getString("post")));
                        for (int i = 0; i < postList.size(); i++) {
                            if (postList.get(i).getId().equals(editedPost.getId())) {
                                postList.set(i, editedPost);
                                postAdapter.notifyItemChanged(i);
                                break;
                            }
                        }
                        break;

                    case "POST_DELETED":
                        String deletedPostId = data.getString("postId");
                        for (int i = 0; i < postList.size(); i++) {
                            if (postList.get(i).getId().toString().equals(deletedPostId)) {
                                postList.remove(i);
                                postAdapter.notifyItemRemoved(i);
                                break;
                            }
                        }
                        break;

                    case "ERROR":
                        Toast.makeText(this, data.getString("message"), Toast.LENGTH_SHORT).show();
                        break;
                }

            } catch (JSONException e) {
                e.printStackTrace();
            }
        });
    }

    @Override
    public void onMessageReceived(String message) {
        handleSocketMessage(message);
    }

    @Override
    public void onError(String error) {
        runOnUiThread(() ->
                Toast.makeText(this, "WebSocket Error: " + error, Toast.LENGTH_SHORT).show()
        );
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        socketManager.disconnect();
    }
}