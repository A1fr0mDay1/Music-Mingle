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

public class LoginActivity extends AppCompatActivity {

    private EditText usernameInput;
    private EditText passwordInput;
    private Button loginButton;
    private Button backButton;

    private static final String LOGIN_URL = "http://coms-3090-021.class.las.iastate.edu:8080/login";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        usernameInput = findViewById(R.id.username_txt);
        passwordInput = findViewById(R.id.password_txt);
        loginButton = findViewById(R.id.login_btn);
        backButton = findViewById(R.id.back_btn);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = usernameInput.getText().toString();
                String password = passwordInput.getText().toString();

                if (!username.isEmpty() && !password.isEmpty()) {
                    loginWithVolley(username, password);
                } else {
                    Toast.makeText(LoginActivity.this, "Please enter both username and password", Toast.LENGTH_SHORT).show();
                }
            }
        });

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish();

            }
        });

    }

    private void loginWithVolley(String username, String password) {
        RequestQueue queue = Volley.newRequestQueue(this);
        String url = LOGIN_URL + "?username=" + username + "&password=" + password;

        StringRequest loginRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    if (response.trim().equalsIgnoreCase("Login successful")) {
                        // ✅ Then fetch full user object
                        String userUrl = "http://coms-3090-021.class.las.iastate.edu:8080/users/" + username;

                        JsonObjectRequest userRequest = new JsonObjectRequest(Request.Method.GET, userUrl, null,
                                userJson -> {
                                    boolean isModerator = userJson.optBoolean("isModerator", false);
                                    Log.d("MODCHECK", "User JSON: " + userJson.toString());


                                    SharedPreferences prefs = getSharedPreferences("MusicMinglePrefs", MODE_PRIVATE);
                                    prefs.edit()
                                            .putString("loggedInUser", username)
                                            .putBoolean("isModerator", true)

                                            .apply();

                                    Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show();
                                    Intent intent = new Intent(this, MainFeedActivity.class);
                                    intent.putExtra("username", username);
                                    startActivity(intent);
                                    finish();
                                },
                                error -> Toast.makeText(this, "Failed to load user details", Toast.LENGTH_SHORT).show());

                        queue.add(userRequest);
                    } else {
                        Toast.makeText(this, "Invalid username or password", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Toast.makeText(this, "Login failed: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                });

        queue.add(loginRequest);
    }
}
