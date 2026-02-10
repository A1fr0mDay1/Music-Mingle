package com.example.musicmingle;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class CreateListActivity extends AppCompatActivity {

    EditText titleInput, descriptionInput;
    Button createListBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_list);

        titleInput = findViewById(R.id.title_input);
        descriptionInput = findViewById(R.id.description_input);
        createListBtn = findViewById(R.id.create_list_btn);

        createListBtn.setOnClickListener(v -> {
            String title = titleInput.getText().toString().trim();
            String description = descriptionInput.getText().toString().trim();

            if (title.isEmpty()) {
                Toast.makeText(this, "Title required", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences prefs = getSharedPreferences("MusicMinglePrefs", MODE_PRIVATE);
            String username = prefs.getString("loggedInUser", null);
            if (username == null) {
                Toast.makeText(this, "Not logged in", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                JSONObject userJson = new JSONObject();
                userJson.put("username", username);

                JSONObject body = new JSONObject();
                body.put("user", userJson);
                body.put("title", title);
                body.put("description", description);

                Log.d("CREATE_LIST", "Sending: " + body.toString());

                String url = "http://coms-3090-021.class.las.iastate.edu:8080/lists/create";

                JsonObjectRequest req = new JsonObjectRequest(
                        Request.Method.POST,
                        url,
                        body,
                        response -> {
                            Toast.makeText(this, "List created!", Toast.LENGTH_SHORT).show();
                            Log.d("CREATE_LIST", "Server response: " + response.toString());
                            finish(); // Return to MyListsActivity
                        },
                        error -> {
                            Toast.makeText(this, "Failed to create list", Toast.LENGTH_SHORT).show();
                            error.printStackTrace();
                        }
                );

                Volley.newRequestQueue(this).add(req);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        });
    }
}
