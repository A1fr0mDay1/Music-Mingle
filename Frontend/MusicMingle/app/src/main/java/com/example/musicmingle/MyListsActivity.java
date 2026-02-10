// MyListsActivity.java
package com.example.musicmingle;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

public class MyListsActivity extends AppCompatActivity {

    private LinearLayout listContainer;
    private String username;
    private static final String BASE_URL = "http://coms-3090-021.class.las.iastate.edu:8080/lists/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_lists);
        findViewById(R.id.create_list_button).setOnClickListener(v -> {
            Intent intent = new Intent(MyListsActivity.this, CreateListActivity.class);
            startActivity(intent);
        });
        findViewById(R.id.back_button).setOnClickListener(v -> finish());


        listContainer = findViewById(R.id.list_container);
        username = getSharedPreferences("MusicMinglePrefs", MODE_PRIVATE)
                .getString("loggedInUser", null);

        fetchLists();
    }

    private void fetchLists() {
        String url = BASE_URL + username;
        Log.d("LIST_FETCH", "Fetching lists for user: " + username);
        RequestQueue queue = Volley.newRequestQueue(this);

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    listContainer.removeAllViews();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject listObj = response.getJSONObject(i);
                            String title = listObj.optString("listTitle", "[Untitled]");
                            String description = listObj.optString("listDescription", "");

                            long listId = listObj.getLong("id");

                            View listItem = getLayoutInflater().inflate(R.layout.item_user_list, listContainer, false);
                            TextView titleView = listItem.findViewById(R.id.list_title);
                            TextView descView = listItem.findViewById(R.id.list_description);

                            titleView.setText(listObj.optString("listTitle", "[Untitled]"));
                            descView.setText(listObj.optString("listDescription", ""));


                            listItem.setOnClickListener(v -> {
                                Intent intent = new Intent(MyListsActivity.this, SingleListActivity.class);
                                Log.d("MY_LISTS", "Launching SingleListActivity with listId = " + listId);
                                intent.putExtra("listId", listId);
                                startActivity(intent);
                            });

                            listContainer.addView(listItem);

                        } catch (Exception e) {
                            Log.e("MyListsActivity", "Error parsing list JSON", e);
                        }
                    }
                },
                error -> Log.e("MyListsActivity", "Request failed", error)
        );

        queue.add(request);
    }
}
