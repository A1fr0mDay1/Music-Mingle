package com.example.musicmingle;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

public class BlockedUsersActivity extends AppCompatActivity {

    private LinearLayout blockedListContainer;
    private String loggedInUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blocked_users);
        findViewById(R.id.close_blocked_screen_btn).setOnClickListener(v -> finish()); // back button


        blockedListContainer = findViewById(R.id.blocked_list_container);

        loggedInUser = getSharedPreferences("MusicMinglePrefs", MODE_PRIVATE)
                .getString("loggedInUser", null);

        fetchBlockedUsers();
    }

    private void fetchBlockedUsers() {
        blockedListContainer.removeAllViews();

        String url = "http://coms-3090-021.class.las.iastate.edu:8080/moderation/blocks";

        try {
            JSONObject body = new JSONObject();
            body.put("username", loggedInUser);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST, url, body,
                    response -> {
                        // Try common response formats:
                        JSONArray users = response.optJSONArray("users");
                        if (users == null) users = response.optJSONArray("blockedUsers");
                        if (users == null) users = response.optJSONArray("blocks");
                        if (users == null) users = response.optJSONArray("content"); // just in case

                        if (users != null) {
                            for (int i = 0; i < users.length(); i++) {
                                JSONObject user = users.optJSONObject(i);
                                if (user != null) addBlockedUserView(user);
                            }
                        } else {
                            Toast.makeText(this, "No blocked users returned", Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> {
                        Toast.makeText(this, "Failed to fetch blocked users", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    });

            Volley.newRequestQueue(this).add(request);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void addBlockedUserView(JSONObject blockedUserObj) {
        String username = blockedUserObj.optString("username", "Unknown");

        View itemView = getLayoutInflater().inflate(R.layout.item_blocked_user, blockedListContainer, false);
        TextView userText = itemView.findViewById(R.id.blocked_username);
        Button unblockBtn = itemView.findViewById(R.id.unblock_button);

        userText.setText(username);
        unblockBtn.setOnClickListener(v -> unblockUser(username, itemView));

        blockedListContainer.addView(itemView);
    }

    private void unblockUser(String blockedUsername, View viewToRemove) {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/moderation/block";

        try {
            JSONObject body = new JSONObject();
            body.put("blockerUsername", loggedInUser);
            body.put("blockedUsername", blockedUsername);

            JsonObjectRequest request = new JsonObjectRequest(Request.Method.DELETE, url, body,
                    response -> {
                        blockedListContainer.removeView(viewToRemove);
                        Toast.makeText(this, "Unblocked " + blockedUsername, Toast.LENGTH_SHORT).show();
                    },
                    error -> Toast.makeText(this, "Failed to unblock " + blockedUsername, Toast.LENGTH_SHORT).show()
            );

            Volley.newRequestQueue(this).add(request);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
