package com.example.musicmingle;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class LoginLandingActivity extends AppCompatActivity {
    private Button backButton;
    private Button submitAlbumButton;
    private Button viewAlbumsButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_landing);

        // Retrieve the username from the intent
        String username = getIntent().getStringExtra("USERNAME");

        // Find UI elements
        TextView welcomeText = findViewById(R.id.welcome_text);
        Button editDetailsButton = findViewById(R.id.edit_details_btn);
        backButton = findViewById(R.id.edit_back_btn);
        submitAlbumButton = findViewById(R.id.loggedin_submitalbum_btn);
        viewAlbumsButton = findViewById(R.id.loggedin_viewalbums_btn);

        // Set welcome message
        welcomeText.setText("Welcome, " + username + "!");

        // Button click listener to go to edit details screen
        editDetailsButton.setOnClickListener(v -> {
            Intent intent = new Intent(LoginLandingActivity.this, EditUserActivity.class);
            intent.putExtra("USERNAME", username); // Pass the username
            startActivity(intent);
        });

        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(LoginLandingActivity.this, MainActivity.class);
            startActivity(intent);
        });

        submitAlbumButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                /* when signup button is pressed, use intent to switch to Signup Activity */
                Intent intent = new Intent(LoginLandingActivity.this, SubmitAlbumActivity.class);
                startActivity(intent);
            }
        });

        viewAlbumsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                /* when signup button is pressed, use intent to switch to Signup Activity */
                Intent intent = new Intent(LoginLandingActivity.this, ViewAlbumsActivity.class);
                startActivity(intent);
            }
        });


    }
}
