package com.example.musicmingle;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

public class EditListActivity extends AppCompatActivity {

    EditText titleEditText, descriptionEditText;
    Button saveButton, deleteButton, manageItemsButton;
    long listId;
    String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_edit);

        titleEditText = findViewById(R.id.edit_list_title);
        descriptionEditText = findViewById(R.id.edit_list_description);
        saveButton = findViewById(R.id.save_list_changes_button);
        deleteButton = findViewById(R.id.delete_list_button);
        manageItemsButton = findViewById(R.id.manage_list_items_button);

        Intent intent = getIntent();
        listId = intent.getLongExtra("listId", -1);
        username = getSharedPreferences("MusicMingle", MODE_PRIVATE).getString("loggedInUser", "");

        // Pre-fill fields if passed
        titleEditText.setText(intent.getStringExtra("title"));
        descriptionEditText.setText(intent.getStringExtra("description"));

        saveButton.setOnClickListener(v -> saveChanges());
        deleteButton.setOnClickListener(v -> deleteList());
        manageItemsButton.setOnClickListener(v -> {
            Intent i = new Intent(EditListActivity.this, ManageListItemsActivity.class);
            i.putExtra("listId", listId);
            startActivity(i);
        });
    }

    private void saveChanges() {
        String title = titleEditText.getText().toString();
        String description = descriptionEditText.getText().toString();

        try {
            JSONObject body = new JSONObject();
            body.put("title", title);
            body.put("description", description);
            JSONObject user = new JSONObject();
            user.put("username", username);
            body.put("user", user);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.PUT,
                    "http://coms-3090-021.class.las.iastate.edu:8080/lists/edit?id=" + listId,
                    body,
                    response -> {
                        Toast.makeText(this, "List updated!", Toast.LENGTH_SHORT).show();
                        finish();
                    },
                    error -> Toast.makeText(this, "Error saving list.", Toast.LENGTH_SHORT).show()
            );

            Volley.newRequestQueue(this).add(request);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error formatting request.", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteList() {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.DELETE,
                "http://coms-3090-021.class.las.iastate.edu:8080/lists/delete?id=" + listId,
                null,
                response -> {
                    Toast.makeText(this, "List deleted!", Toast.LENGTH_SHORT).show();
                    finish();
                },
                error -> Toast.makeText(this, "Error deleting list.", Toast.LENGTH_SHORT).show()
        );

        Volley.newRequestQueue(this).add(request);
    }
}
