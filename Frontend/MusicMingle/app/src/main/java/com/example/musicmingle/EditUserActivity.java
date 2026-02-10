package com.example.musicmingle;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class EditUserActivity extends AppCompatActivity {

    private EditText newUsernameInput;
    private EditText newPasswordInput;
    private EditText newBioInput;
    private Button saveButton;
    private Button cancelButton;

    private static final String UPDATE_URL = "http://coms-3090-021.class.las.iastate.edu:8080";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit);

        newUsernameInput = findViewById(R.id.new_username_txt);
        newPasswordInput = findViewById(R.id.new_password_txt);
        newBioInput = findViewById(R.id.new_bio_txt);
        saveButton = findViewById(R.id.save_btn);
        cancelButton = findViewById(R.id.cancel_btn);
        findViewById(R.id.blocked_users_button).setOnClickListener(v -> {
            Intent intent = new Intent(EditUserActivity.this, BlockedUsersActivity.class);
            startActivity(intent);
        });


        Intent intent = getIntent();


        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String originalUsername = getIntent().getStringExtra("USERNAME"); // Get original username
                String newUsername = newUsernameInput.getText().toString().trim();
                String newPassword = newPasswordInput.getText().toString().trim();
                String newBio = newBioInput.getText().toString().trim();

                if (newUsername.isEmpty() && newPassword.isEmpty() && newBio.isEmpty()) {
                    Toast.makeText(EditUserActivity.this, "Please enter a new username, password, or bio", Toast.LENGTH_SHORT).show();
                } else {
                    if (!newUsername.isEmpty()) {
                        updateUsername(originalUsername, newUsername);
                    }
                    if (!newPassword.isEmpty()) {
                        updatePassword(originalUsername, newPassword);
                    }
                    if (!newBio.isEmpty()) {
                        updateBio(originalUsername, newBio);
                    }
                }

            }
        });

        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Close the activity and return to the previous screen
            }
        });
    }

    private void updateUsername(String originalUsername, String newUsername) {
        RequestQueue queue = Volley.newRequestQueue(this);
        String requestURL = UPDATE_URL + "/user/" + originalUsername + "/updateUsername?newUsername=" + newUsername;

        StringRequest editRequest = new StringRequest(Request.Method.PUT, requestURL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        if (response.contains("successfully")) {
                            Toast.makeText(EditUserActivity.this, "Username Updated Successfully", Toast.LENGTH_SHORT).show();

                            // Redirect back to main screen
                            Intent intent = new Intent(EditUserActivity.this, ProfileActivity.class);
                            intent.putExtra("USERNAME", newUsername);
                            startActivity(intent);
                            finish();
                        } else {
                            // Toast.makeText(EditUserActivity.this, "Edit could not be completed, please try again", Toast.LENGTH_SHORT).show();
                            Toast.makeText(EditUserActivity.this, response ,Toast.LENGTH_LONG).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Toast.makeText(EditUserActivity.this, "Username update failed: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        Toast.makeText(EditUserActivity.this, error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });

        queue.add(editRequest);
    }

    private void updatePassword(String originalUsername, String newPassword) {
        RequestQueue queue = Volley.newRequestQueue(this);
        String requestURL = UPDATE_URL + "/user/" + originalUsername + "/updatePassword?newPassword=" + newPassword;

        StringRequest editRequest = new StringRequest(Request.Method.PUT, requestURL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        if (response.contains("successfully") || response.equalsIgnoreCase("Login Successful")) {
                            Toast.makeText(EditUserActivity.this, "Password Updated Successfully", Toast.LENGTH_SHORT).show();

                            // Redirect back to main screen
                            Intent intent = new Intent(EditUserActivity.this, ProfileActivity.class);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(EditUserActivity.this, "Edit could not be completed, please try again.", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(EditUserActivity.this, "Password update failed: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });

        queue.add(editRequest);
    }

    private void updateBio(String username, String newBio) {
        RequestQueue queue = Volley.newRequestQueue(this);
        String url = UPDATE_URL + "/users/" + username + "/bio";

        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("request", newBio);
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to create request body", Toast.LENGTH_SHORT).show();
            return;
        }

        StringRequest bioRequest = new StringRequest(Request.Method.PUT, url,
                response -> {
                    Toast.makeText(EditUserActivity.this, response, Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(EditUserActivity.this, ProfileActivity.class);
                    startActivity(intent);
                    finish();
                },
                error -> {
                    String errorMsg = "Unknown error";
                    if (error.networkResponse != null) {
                        errorMsg = "Status code: " + error.networkResponse.statusCode;
                        try {
                            String body = new String(error.networkResponse.data, "UTF-8");
                            errorMsg += "\nBody: " + body;
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    Toast.makeText(EditUserActivity.this, "Bio update failed: " + errorMsg, Toast.LENGTH_LONG).show();
                }) {
            @Override
            public String getBodyContentType() {
                return "application/json";
            }

            @Override
            public byte[] getBody() {
                return jsonBody.toString().getBytes();
            }
        };

        queue.add(bioRequest);
    }




}