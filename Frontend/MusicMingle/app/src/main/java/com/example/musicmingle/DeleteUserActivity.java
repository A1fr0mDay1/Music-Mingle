package com.example.musicmingle;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

public class DeleteUserActivity extends AppCompatActivity {
    private Button deleteAccountBtn; // define delete account button variable

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete_user);

        /* initialize UI elements */
        deleteAccountBtn = findViewById(R.id.delete_account_btn);  // link to delete account button edtext in the Delete User activity XML

        /* click listener on signup button pressed */
        deleteAccountBtn.setOnClickListener(new View.OnClickListener() {
           @Override
           public void onClick(View v) {
               deleteUserAccount();

               /* when delete account button is pressed, use intent to switch to Main Activity */
               Intent intent = new Intent(DeleteUserActivity.this, MainActivity.class);
               startActivity(intent);  // go to MainActivity with the key-value data
           }
        });
    }
    private void deleteUserAccount() {
//        Mock server url will need to be replaced with actual url
        String url = "https://a0753cda-211e-4702-9370-aff26a173f34.mock.pstmn.io/user-info";

        //creates a string request with the delete method
        StringRequest deleteRequest = new StringRequest(Request.Method.DELETE, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Toast.makeText(getApplicationContext(), "Account Successfully Deleted", Toast.LENGTH_LONG).show();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(DeleteUserActivity.this, "Error Deleting Account", Toast.LENGTH_LONG).show();
                    }
                });
        // queue for volley
        Volley.newRequestQueue(DeleteUserActivity.this).add(deleteRequest);
    }
}
