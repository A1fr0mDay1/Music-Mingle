package com.example.musicmingle;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

public class SingleListActivity extends AppCompatActivity {

    TextView titleText, descText;
    LinearLayout container;
    long listId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_single_list);

        titleText = findViewById(R.id.single_list_title);
        descText = findViewById(R.id.single_list_description);
        container = findViewById(R.id.attributed_container_layout);
        findViewById(R.id.manage_items_button).setOnClickListener(v -> {
            Intent intent = new Intent(SingleListActivity.this, ManageListItemsActivity.class);
            intent.putExtra("listId", listId);
            startActivity(intent);
        });

        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        listId = getIntent().getLongExtra("listId", -1);
        Log.d("SINGLE_LIST", "Loading list with ID: " + listId);

        if (listId != -1) {
            loadListData(listId);
        }
    }

    private void loadListData(long id) {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/lists/id/" + id;
        Log.d("SINGLE_LIST", "Requesting URL: " + url);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    titleText.setText(response.optString("listTitle", "[Untitled]"));
                    descText.setText(response.optString("listDescription", ""));

                    JSONArray contents = response.optJSONArray("contents");
                    Log.d("SINGLE_LIST", "Response contents: " + contents);

                    if (contents != null) {
                        for (int i = 0; i < contents.length(); i++) {
                            JSONObject obj = contents.optJSONObject(i);
                            if (obj == null) continue;

                            String note = obj.optString("attribution", "");
                            String type = obj.optString("attributionType", "");
                            Log.d("SINGLE_LIST", "Item type: " + type);

                            String display = "Unknown item";
                            JSONObject content = null;

                            switch (type) {
                                case "ALBUM":
                                    content = obj.optJSONObject("albumInfo");
                                    display = "Album: " + (content != null ? content.optString("title", "Unknown") : "Unknown");
                                    break;
                                case "REVIEW":
                                    content = obj.optJSONObject("review");
                                    display = "Review ID: " + (content != null ? content.optString("id", "Unknown") : "Unknown");
                                    break;
                                case "USER":
                                    content = obj.optJSONObject("userInfo");
                                    display = "User: " + (content != null ? content.optString("username", "Unknown") : "Unknown");
                                    break;
                                case "SONG":
                                    content = obj.optJSONObject("song");
                                    display = "Song: " + (content != null ? content.optString("title", "Unknown") : "Unknown");
                                    break;
                            }

                            View itemView = LayoutInflater.from(this).inflate(R.layout.item_attributed, container, false);
                            TextView label = itemView.findViewById(R.id.attributed_item_label);
                            TextView comment = itemView.findViewById(R.id.attributed_item_note);

                            label.setText(display);
                            comment.setText(note);
                            container.addView(itemView);
                        }
                    } else {
                        Log.d("SINGLE_LIST", "No contents array in response");
                    }
                },
                error -> {
                    Log.e("SINGLE_LIST", "Failed to load list", error);
                    Toast.makeText(this, "Failed to load list data", Toast.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(this).add(request);
    }
}
