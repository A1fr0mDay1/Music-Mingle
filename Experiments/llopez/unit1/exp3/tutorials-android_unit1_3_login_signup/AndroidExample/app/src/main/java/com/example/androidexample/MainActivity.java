package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RatingBar;
import android.widget.TextView;

//           ---------------------------------------------------------------------------------------------
//           Suggestions for future:
//           ---------------------------------------------------------------------------------------------
//           add an authentication feature that if a user signs up they can log in and they are recognized
//           add a feature to add constraints fo like 8 char or more
//           work on the stars showing more that 5
//           allow more that .5 and whole number options
//           ---------------------------------------------------------------------------------------------

public class MainActivity extends AppCompatActivity {

    private TextView messageText;   // define message textview variable
    private TextView usernameText;  // define username textview variable
    private TextView notAMemberText;// define not a member textview variable
    private TextView getStarted;    // define get started textview variable
    private Button loginButton;     // define login button variable
    private Button signupButton;    // define signup button variable
    private Button backButton;         //define back button variable
    private RatingBar ratingBar;    // define rating bar variable
    private TextView ratingIsText;      //define rate here TextView variable

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);                 // link to Main activity XML

        /* initialize UI elements */
        messageText = findViewById(R.id.main_msg_txt);          // link to message textview in the Main activity XML
        usernameText = findViewById(R.id.main_username_txt);    // link to username textview in the Main activity XML
        loginButton = findViewById(R.id.main_login_btn);        // link to login button in the Main activity XML
        signupButton = findViewById(R.id.main_signup_btn);      // link to signup button in the Main activity XML
        notAMemberText = findViewById(R.id.main_notAMember_txt);// link to not a member text in the Main activity XML
        getStarted = findViewById(R.id.main_getStarted_txt);    // link to get started text in the Main activity XML
        backButton = findViewById(R.id.btnBack);                   // link to back button in the Main activity XML

        /* Rating Bar */
        ratingBar = findViewById(R.id.main_ratingBar);          // link to rating bar in the Main activity XML
        ratingIsText = findViewById(R.id.main_rate_is_txt);     // link to rating bar in the Main activity XML
        int numberOfStars = ratingBar.getNumStars();            // get total number of stars of rating bar

        /* extract data passed into this activity from another activity */
        Bundle extras = getIntent().getExtras();
        if(extras == null) {
            messageText.setText("MusicMingle");
            usernameText.setVisibility(View.INVISIBLE);             // set username text invisible initially
            ratingBar.setVisibility(View.INVISIBLE);                // set rating bar invisible initially
            backButton.setVisibility(View.INVISIBLE);                  // set back button invisible initially
            ratingIsText.setVisibility(View.INVISIBLE);             // set rate here text invisible initially
        } else {
            messageText.setText("Welcome");
            usernameText.setText(extras.getString("USERNAME"));// this will come from LoginActivity
            loginButton.setVisibility(View.INVISIBLE);              // set login button invisible
            signupButton.setVisibility(View.INVISIBLE);             // set signup button invisible
            notAMemberText.setVisibility(View.INVISIBLE);           // set not a member text invisible
            getStarted.setVisibility(View.INVISIBLE);               // set signup button invisible
            backButton.setVisibility(View.VISIBLE);                    // set back button visible
        }

        ratingBar.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            @Override
            public void onRatingChanged(RatingBar ratingBar, float rating, boolean fromUser) {
                if(fromUser){
                    ratingIsText.setText("Rating is: " + String.format("%2.1f", rating));
                }
            }
        });

        /* click listener on login button pressed */
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /* when login button is pressed, use intent to switch to Login Activity */
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);  //go to LoginActivity
            }
        });

        /* click listener on signup button pressed */
        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /* when signup button is pressed, use intent to switch to Signup Activity */
                Intent intent = new Intent(MainActivity.this, SignupActivity.class);
                startActivity(intent);  //go to SignupActivity
            }
        });

        /* click listener on back button pressed */
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /* when back btn is pressed, switch back to MainActivity */
                Intent intent = new Intent(MainActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });
    }
}