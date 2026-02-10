package com.example.musicmingle;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;

public class DMUserListActivity extends AppCompatActivity {

    private LinearLayout userListContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dm_user_list);

        userListContainer = findViewById(R.id.user_list_container);

        fetchAllUsers();
        findViewById(R.id.back_button).setOnClickListener(v -> finish());

    }

    private void fetchAllUsers() {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/users"; // GET all users


        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONArray users = new JSONArray(response);
                        for (int i = 0; i < users.length(); i++) {
                            String username = users.getJSONObject(i).getString("username");
                            addUserButton(username);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Failed to load users", Toast.LENGTH_SHORT).show()
        );

        queue.add(request);
    }

    private void addUserButton(String username) {
        Button btn = new Button(this);
        btn.setText(username);
        btn.setOnClickListener(v -> {
            Intent intent = new Intent(this, DirectMessageActivity.class);
            intent.putExtra("recipientUser", username);
            startActivity(intent);
        });

        userListContainer.addView(btn);
    }
}
