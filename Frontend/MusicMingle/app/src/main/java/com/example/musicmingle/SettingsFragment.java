package com.example.musicmingle;

import android.os.Bundle;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

public class SettingsFragment extends Fragment{

    private Button deleteAccountButton;    // define delete account button variable

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        //inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        deleteAccountButton = view.findViewById(R.id.delete_account_btn);    // link to delete account button in the Main activity XML

        //get username from arguments
        String username = getArguments().getString("USERNAME");

        deleteAccountButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteUserAccount(username);
            }

        });
        return view;
    }
    public void deleteUserAccount(String username) {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/users/" + username;
//        String url = "https://a0753cda-211e-4702-9370-aff26a173f34.mock.pstmn.io/user-info" + username;

        //creates a string request with the delete method
        StringRequest deleteRequest = new StringRequest(Request.Method.DELETE, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Toast.makeText(getActivity(), "Account Successfully Deleted", Toast.LENGTH_LONG).show();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("DELETE ERROR", error.toString());
                        Toast.makeText(getActivity(), "Error Deleting Account", Toast.LENGTH_LONG).show();
                    }
                });
        Volley.newRequestQueue(getActivity()).add(deleteRequest);
        }
    }