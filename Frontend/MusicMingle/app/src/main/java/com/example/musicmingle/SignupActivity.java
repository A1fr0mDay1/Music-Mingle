package com.example.musicmingle;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;

import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SignupActivity extends AppCompatActivity {
    private EditText usernameEditText;  // define username edittext variable
    private EditText passwordEditText;  // define password edittext variable
    private EditText confirmEditText;   // define confirm edittext variable
    private EditText emailEditText;   // define email edittext variable
    private Button signupButton;        // define signup button variable
    private Button backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        /* initialize UI elements */
        usernameEditText = findViewById(R.id.signup_username_edt);  // link to username edtext in the Signup activity XML
        emailEditText = findViewById(R.id.email_edt);  // link to email edtext in the Signup activity XML
        passwordEditText = findViewById(R.id.signup_password_edt);  // link to password edtext in the Signup activity XML
        confirmEditText = findViewById(R.id.signup_confirm_edt);    // link to confirm edtext in the Signup activity XML
        signupButton = findViewById(R.id.signup_signup_btn);  // link to signup button in the Signup activity XML
        backButton = findViewById(R.id.signup_back_btn);


        /* click listener on signup button pressed */
        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                /* grab strings from user inputs */
                String username = usernameEditText.getText().toString();
                String password = passwordEditText.getText().toString();
                String email = emailEditText.getText().toString();
                String confirm = confirmEditText.getText().toString();
                String userId = usernameEditText.getText().toString();

                // add check password length and add minimum requirements
                if(username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
                    Toast.makeText(getApplicationContext(), "Please fill out all fields", Toast.LENGTH_LONG).show();
                    return;
                }
                if (!isValidPassword(password)){
                    Toast.makeText(getApplicationContext(), "Password must be at least 8 characters, including 1 special character and 1 number", Toast.LENGTH_LONG).show();
                    return;
                }
                if (!password.equals(confirm)) {
                    Toast.makeText(getApplicationContext(), "Password don't match", Toast.LENGTH_LONG).show();
                }
                signupUser(username, password, email, userId);

                //navigates to home activity
//                navigateToHomeActivity(username, password, email);
            }
        });

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SignupActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });
    }

    public boolean isValidPassword(String password){
        if(password.length() < 8) {
            return false;
        }
        String regex = "^(?=.*[0-9])(?=.*[!@#$%^&*(),.?\":{}|<>]).{8,}$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(password);
        return matcher.matches();
    }

    public void signupUser(String username, String password, String email, String userId) {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/users";
//        String url = "https://a0753cda-211e-4702-9370-aff26a173f34.mock.pstmn.io/user-info/"; //mock server link

        // JSON object hold user data
        JSONObject userData = new JSONObject();
        try {
            userData.put("username", username);
            userData.put("email", email);
            userData.put("password", password);
        } catch (Exception e) {
            e.printStackTrace();
        }

        //creates a JSON request so data can be sent
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, userData, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                Log.d("Response", response.toString());
                Toast.makeText(SignupActivity.this, "Successfully Signed Up", Toast.LENGTH_LONG).show();

                navigateToHomeActivity(username, password, email);
            }
        },
            new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
//                    Toast.makeText(SignupActivity.this, "Error", Toast.LENGTH_LONG).show();
                    navigateToHomeActivity(username, password, email);
                }
            });
        // queue for volley
        Volley.newRequestQueue(SignupActivity.this).add(jsonObjectRequest);
    }

    //navigates from SignupActivity to HomeActivity
    public void navigateToHomeActivity(String username, String password, String email) {
        Intent intent = new Intent(SignupActivity.this, HomeActivity.class);
        intent.putExtra("USERNAME", username);
        intent.putExtra("PASSWORD", password);
        intent.putExtra("EMAIL", email);
        startActivity(intent);
    }
}

