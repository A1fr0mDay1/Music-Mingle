package com.example.musicmingle;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashSet;

public class ProfileActivity extends AppCompatActivity {

    private TextView usernameText, bioText, reviewAlbum, reviewRating, reviewBody;
    private ImageView profileImage;
    private Button messageBtn, settingsBtn, friendsBtn, reviewsBtn, followBtn, reportBtn, blockBtn, modPanelBtn, listsBtn, recommendBtn;

    private String profileUser;
    private String loggedInUser;
    private boolean isFollowing = false;
    private boolean isBlocked = false;


    private static final String BASE_URL = "http://coms-3090-021.class.las.iastate.edu:8080/users/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Views
        usernameText = findViewById(R.id.profile_username);
        bioText = findViewById(R.id.profile_bio);
        profileImage = findViewById(R.id.profile_image);
        messageBtn = findViewById(R.id.message_button);
        settingsBtn = findViewById(R.id.settings_button);
        friendsBtn = findViewById(R.id.friends_button);
        reviewsBtn = findViewById(R.id.reviews_button);
        reviewAlbum = findViewById(R.id.review_album);
        reviewRating = findViewById(R.id.review_rating);
        reviewBody = findViewById(R.id.review_body);
        followBtn = findViewById(R.id.follow_button);
        reportBtn = findViewById(R.id.report_button);
        blockBtn = findViewById(R.id.block_button);
        modPanelBtn = findViewById(R.id.mod_panel_button);
        listsBtn = findViewById(R.id.lists_button);
        Log.d("MODCHECK", "modPanelBtn is null? " + (modPanelBtn == null));
        modPanelBtn.setVisibility(View.GONE); // default
        recommendBtn = findViewById(R.id.reccomend_button);


        SharedPreferences prefs = getSharedPreferences("MusicMinglePrefs", MODE_PRIVATE);
        loggedInUser = prefs.getString("loggedInUser", null);
        profileUser = getIntent().getStringExtra("username");
        if (profileUser == null) profileUser = loggedInUser;
        usernameText.setText(profileUser);

        // Hide report/block when viewing your own profile
        if (profileUser.equals(loggedInUser)) {
            reportBtn.setVisibility(View.GONE);
            blockBtn.setVisibility(View.GONE);
        } else {
            reportBtn.setVisibility(View.VISIBLE);
            blockBtn.setVisibility(View.VISIBLE);
            checkBlockStatus();
        }

        // REPORT button hiding
        reportBtn.setOnClickListener(v -> showReportDialog());

        // BLOCK/UNBLOCK button hiding
        blockBtn.setOnClickListener(v -> {
            if (isBlocked) {
                unblockUser();
            } else {
                confirmBlockUser();
            }
        });

        fetchProfileData();
        testVolleyConnection();


        if (profileUser != null && profileUser.equals(loggedInUser)) {
            settingsBtn.setVisibility(View.VISIBLE);
            messageBtn.setVisibility(View.GONE);
            followBtn.setVisibility(View.GONE);
            boolean isMod = prefs.getBoolean("isModerator", false);
            Log.d("MODCHECK", "isModerator = " + isMod);

            if (isMod) {
                modPanelBtn.setVisibility(View.VISIBLE);
                modPanelBtn.setOnClickListener(v -> {
                    Intent intent = new Intent(ProfileActivity.this, ModerationPanelActivity.class);
                    startActivity(intent);
                });
            }

        } else {
            settingsBtn.setVisibility(View.GONE);
            messageBtn.setVisibility(View.VISIBLE);
            followBtn.setVisibility(View.VISIBLE);
            checkFollowingStatus();
        }

        messageBtn.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, DirectMessageActivity.class);
            intent.putExtra("recipientUser", profileUser);
            startActivity(intent);
        });

        followBtn.setOnClickListener(v -> {
            if (isFollowing) {
                unfollowUser();
            } else {
                followUser();
            }
        });

        listsBtn.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, MyListsActivity.class);
            startActivity(intent);
        });

        settingsBtn.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, EditUserActivity.class);
            intent.putExtra("USERNAME", loggedInUser);
            intent.putExtra("BIO", bioText.getText().toString());
            startActivity(intent);
        });

        friendsBtn.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, FollowingListActivity.class);
            intent.putExtra("username", profileUser);  // Pass the correct profile's username
            startActivity(intent);
        });


        reviewsBtn.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, UserReviewsActivity.class);
            intent.putExtra("username", profileUser);
            startActivity(intent);
        });

//        Button viewAllUsersBtn = findViewById(R.id.view_all_users_button);
//        viewAllUsersBtn.setOnClickListener(v -> {
//            Intent intent = new Intent(ProfileActivity.this, DMUserListActivity.class);
//            startActivity(intent);
//        });

        findViewById(R.id.back_button).setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, MainFeedActivity.class);
            startActivity(intent);
            finish();
        });


    }

    private void fetchProfileData() {
        String url = BASE_URL + profileUser;
        RequestQueue queue = Volley.newRequestQueue(this);
        Log.d("PROFILE_FETCH", "Fetching profile for user: " + profileUser);

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    Log.d("PROFILE_RESPONSE", "Raw response: " + response); // Log full response
                    try {
                        JSONObject obj = new JSONObject(response);
                        usernameText.setText(obj.getString("username"));
                        bioText.setText(obj.optString("bio", ""));

                        JSONArray reviews = obj.optJSONArray("reviews");
                        if (reviews != null && reviews.length() > 0) {
                            JSONObject latestReview = reviews.getJSONObject(reviews.length() - 1);

                            JSONObject album = latestReview.getJSONObject("album");
                            String title = album.optString("title", "Unknown Album");
                            String artist = album.optString("artist", "Unknown Artist");

                            int rating = latestReview.optInt("rating", 0);
                            String body = latestReview.optString("review", "");

                            reviewAlbum.setText(title + " / " + artist);
                            reviewRating.setText("★".repeat(rating) + "☆".repeat(5 - rating));
                            reviewBody.setText(body);
                        } else {
                            reviewAlbum.setText("No reviews yet");
                            reviewRating.setText("");
                            reviewBody.setText("");
                        }



                    } catch (JSONException e) {
                        Log.e("PROFILE_RESPONSE", "JSON parsing failed", e);
                    }
                },
                error -> {
                    Log.e("PROFILE_ERROR", "Volley request failed", error);
                    Toast.makeText(this, "Failed to load profile", Toast.LENGTH_SHORT).show();
                });


        queue.add(request);
    }

    private void checkFollowingStatus() {
        String url = BASE_URL + loggedInUser;
        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject userObj = new JSONObject(response);
                        JSONArray followingArray = userObj.getJSONArray("following");
                        isFollowing = false;

                        for (int i = 0; i < followingArray.length(); i++) {
                            JSONObject followedUser = followingArray.getJSONObject(i);
                            String followedUsername = followedUser.getString("username");
                            if (followedUsername.equals(profileUser)) {
                                isFollowing = true;
                                break;
                            }
                        }

                        updateFollowButton();
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing follow status", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Could not check follow status", Toast.LENGTH_SHORT).show();
                });

        queue.add(request);
    }


    private void updateFollowButton() {
        followBtn.setText(isFollowing ? "Unfollow" : "Follow");
    }

    private void followUser() {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/follow?username=" + loggedInUser + "&toFollow=" + profileUser;
        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    isFollowing = true;
                    updateFollowButton();
                    Toast.makeText(this, "Followed " + profileUser, Toast.LENGTH_SHORT).show();
                },
                error -> {
                    Log.e("FOLLOW_ERROR", "Follow failed", error);
                    Toast.makeText(this, "Follow failed", Toast.LENGTH_SHORT).show();
                });

        queue.add(request);
    }

    private void unfollowUser() {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/follow?username=" + loggedInUser + "&toFollow=" + profileUser;
        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest request = new StringRequest(Request.Method.DELETE, url,
                response -> {
                    isFollowing = false;
                    updateFollowButton();
                    Toast.makeText(this, "Unfollowed " + profileUser, Toast.LENGTH_SHORT).show();
                },
                error -> {
                    Log.e("UNFOLLOW_ERROR", "Unfollow failed", error);
                    Toast.makeText(this, "Unfollow failed", Toast.LENGTH_SHORT).show();
                });

        queue.add(request);
    }



    private void fetchReviewById(int reviewId) {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/reviews/" + reviewId;
        RequestQueue queue = Volley.newRequestQueue(this);
        Log.d("REVIEW_FETCH", "Fetching review ID: " + reviewId);

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject review = new JSONObject(response);

                        // 🎯 Fix: handle album object properly
                        JSONObject album = review.getJSONObject("album");
                        String title = album.optString("title", "Unknown Album");
                        String artist = album.optString("artist", "Unknown Artist");

                        int rating = review.optInt("rating", 0);
                        String body = review.optString("review", "");

                        reviewAlbum.setText(title + " / " + artist);
                        reviewRating.setText("★".repeat(rating) + "☆".repeat(5 - rating));
                        reviewBody.setText(body);

                    } catch (JSONException e) {
                        Log.e("REVIEW_PARSE_ERROR", "Error parsing review JSON", e);
                    }
                },
                error -> {
                    Log.e("REVIEW_FETCH_ERROR", "Failed to fetch review", error);
                    Toast.makeText(this, "Failed to load review", Toast.LENGTH_SHORT).show();
                });

        queue.add(request);
    }


    private void testVolleyConnection() {
        String testUrl = "https://jsonplaceholder.typicode.com/users/1";
        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest testRequest = new StringRequest(Request.Method.GET, testUrl,
                response -> {
                    Log.d("VOLLEY_TEST", "Success! Response: " + response);
                    // Toast.makeText(this, "Volley is working!", Toast.LENGTH_SHORT).show();
                },
                error -> {
                    Log.e("VOLLEY_TEST", "Volley test failed", error);
                    // Toast.makeText(this, "Volley test failed", Toast.LENGTH_SHORT).show();
                });

        queue.add(testRequest);
    }

    private void checkBlockStatus() {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/moderation/isBlocked";

        try {
            JSONObject body = new JSONObject();
            body.put("blockerUsername", loggedInUser);
            body.put("blockedUsername", profileUser);

            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, body,
                    response -> {
                        isBlocked = response.optBoolean("blocked", false);  // ✅ read actual value
                        updateBlockButton();
                    },
                    error -> {
                        Log.e("BLOCK_STATUS", "Error checking block status", error);
                        isBlocked = false;
                        updateBlockButton();
                    });

            Volley.newRequestQueue(this).add(request);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void updateBlockButton() {
        blockBtn.setText(isBlocked ? "Unblock" : "Block");
    }

    private void confirmBlockUser() {
        new AlertDialog.Builder(this)
                .setTitle("Block " + profileUser + "?")
                .setMessage("This will prevent them from messaging or following you.")
                .setPositiveButton("Block", (dialog, which) -> blockUser())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void blockUser() {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/moderation/block";

        try {
            JSONObject body = new JSONObject();
            body.put("blockerUsername", loggedInUser);
            body.put("blockedUsername", profileUser);

            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, body,
                    response -> {
                        isBlocked = true;
                        updateBlockButton();
                        Toast.makeText(this, "User blocked", Toast.LENGTH_SHORT).show();
                    },
                    error -> {
                        Toast.makeText(this, "Failed to block user", Toast.LENGTH_SHORT).show();
                    });

            Volley.newRequestQueue(this).add(request);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void unblockUser() {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/moderation/block";

        try {
            JSONObject body = new JSONObject();
            body.put("blockerUsername", loggedInUser);
            body.put("blockedUsername", profileUser);

            JsonObjectRequest request = new JsonObjectRequest(Request.Method.DELETE, url, body,
                    response -> {
                        isBlocked = false;
                        updateBlockButton();
                        Toast.makeText(this, "User unblocked", Toast.LENGTH_SHORT).show();
                    },
                    error -> {
                        Toast.makeText(this, "Failed to unblock user", Toast.LENGTH_SHORT).show();
                        isBlocked = false;
                        updateBlockButton();
                    });

            Volley.newRequestQueue(this).add(request);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showReportDialog() {
        EditText reasonInput = new EditText(this);
        reasonInput.setHint("Reason for report");

        new AlertDialog.Builder(this)
                .setTitle("Report " + profileUser)
                .setMessage("Please provide a reason:")
                .setView(reasonInput)
                .setPositiveButton("Submit", (dialog, which) -> {
                    String reason = reasonInput.getText().toString().trim();
                    if (!reason.isEmpty()) {
                        sendReport(reason);
                    } else {
                        Toast.makeText(this, "Reason cannot be empty", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void sendReport(String reason) {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/moderation/report";

        try {
            JSONObject body = new JSONObject();
            body.put("reporterUsername", loggedInUser);
            body.put("reportedUsername", profileUser);
            body.put("reason", reason);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST, url, body,
                    response -> Toast.makeText(this, "Report submitted", Toast.LENGTH_SHORT).show(),
                    error -> {
                        Toast.makeText(this, "Failed to submit report", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    });

            Volley.newRequestQueue(this).add(request);
        } catch (Exception e) {
            Toast.makeText(this, "Failed to build report", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }


}