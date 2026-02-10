package com.example.musicmingle;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class FollowingListActivity extends AppCompatActivity {

    private ListView followingListView;
    private ArrayList<String> followingList = new ArrayList<>();
    private Button backBtn;
    private TextView followingHeader;
    private static final String BASE_URL = "http://coms-3090-021.class.las.iastate.edu:8080/users/";

    private String profileUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_following_list);

        followingListView = findViewById(R.id.following_list);
        backBtn = findViewById(R.id.back_button);
        followingHeader = findViewById(R.id.following_header);

        profileUser = getIntent().getStringExtra("username");
        if (profileUser != null) {
            followingHeader.setText(profileUser + "'s Following");
            fetchFollowingList(profileUser);
        } else {
            Toast.makeText(this, "No user specified", Toast.LENGTH_SHORT).show();
            finish();
        }

        backBtn.setOnClickListener(v -> finish());
    }

    private void fetchFollowingList(String username) {
        String url = BASE_URL + username;
        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray array = response.getJSONArray("following");
                        followingList.clear();
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject userObj = array.getJSONObject(i);
                            String followedUsername = userObj.optString("username", "Unknown");
                            followingList.add(followedUsername);
                        }
                        setupAdapter();
                    } catch (JSONException e) {
                        Toast.makeText(this, "Error parsing following list", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Failed to load following list", Toast.LENGTH_SHORT).show());

        queue.add(request);
    }

    private void setupAdapter() {
        FollowingUserAdapter customAdapter = new FollowingUserAdapter(this, followingList);
        followingListView.setAdapter(customAdapter);

        followingListView.setOnItemClickListener((parent, view, position, id) -> {
            String selectedUser = followingList.get(position);
            Intent intent = new Intent(FollowingListActivity.this, ProfileActivity.class);
            intent.putExtra("username", selectedUser);
            startActivity(intent);
        });
    }

    // Inner adapter class
    class FollowingUserAdapter extends ArrayAdapter<String> {

        private final Context context;
        private final ArrayList<String> usernames;

        public FollowingUserAdapter(Context context, ArrayList<String> usernames) {
            super(context, R.layout.item_following_user, usernames);
            this.context = context;
            this.usernames = usernames;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            String username = usernames.get(position);

            if (convertView == null) {
                LayoutInflater inflater = LayoutInflater.from(context);
                convertView = inflater.inflate(R.layout.item_following_user, parent, false);
            }

            TextView usernameText = convertView.findViewById(R.id.followed_username);
            usernameText.setText(username);

            return convertView;
        }
    }
}
