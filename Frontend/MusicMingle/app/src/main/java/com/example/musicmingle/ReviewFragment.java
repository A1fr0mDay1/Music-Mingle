package com.example.musicmingle;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

public class ReviewFragment extends Fragment {

    private Button submitReviewBtn;         // define submit review button variable
    private Button deleteReviewBtn;         // define submit review button variable
    private Button updateReviewBtn;         // define submit review button variable
    private Button getReviewBtn;         // define submit review button variable
    private RatingBar ratingBar;         // define rating bar variable
    private EditText reviewText;         // define review text variable
    private String username;            // define username variable
    private EditText albumArtist;       // define album artist
    private EditText albumTitle;        // define album title
    private EditText albumYear;         // define album year
    private Long storedReviewId;        // define store review id


    private interface AlbumFetchCallback {
        void onAlbumFetched(JSONObject album);
        void onError(String errorMessage);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        //inflate the layout for fragment
        View view = inflater.inflate(R.layout.fragment_review, container, false);

        submitReviewBtn = view.findViewById(R.id.submit_review_btn);
//        deleteReviewBtn = view.findViewById(R.id.delete_review_btn);
//        updateReviewBtn = view.findViewById(R.id.update_review_btn);
//        getReviewBtn = view.findViewById(R.id.get_review_btn);
//        reviewText = view.findViewById(R.id.review_text);
        ratingBar = view.findViewById(R.id.rating_bar);

        albumArtist = view.findViewById(R.id.album_artist_text);
        albumTitle = view.findViewById(R.id.album_title_text);
        albumYear = view.findViewById(R.id.album_year_text);

        username = getArguments().getString("USERNAME");

        loadLastReview();

        submitReviewBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public synchronized void onClick(View v) {
                Float rating = ratingBar.getRating();
                String review = reviewText.getText().toString();
                String albumArtistText = albumArtist.getText().toString();
                String albumTitleText = albumTitle.getText().toString();

                if(rating == 0 || review.isEmpty()) {
                    Toast.makeText(getContext(), "Please rate and write your review", Toast.LENGTH_LONG).show();
                    return;
                }
                getAlbum(albumArtistText, albumTitleText, new AlbumFetchCallback() {
                    @Override
                    public void onAlbumFetched(JSONObject album) {
                        //once album fetched, submit review
                        submitReview(username, rating, review, album);

                        Toast.makeText(getContext(), "Review Submitted: Rating is " + rating + "\n" + review, Toast.LENGTH_LONG).show();

                        ratingBar.setRating(0);
                        reviewText.setText("");
                    }

                    @Override
                    public void onError(String errorMessage) {
                        Toast.makeText(getContext(), "Error fetching album: " + errorMessage, Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
        deleteReviewBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Long reviewID = getStoredReviewId();
                if(reviewID != null){
                    deleteReview(username, reviewID);
                } else{
                    Toast.makeText(getActivity(), "No review ID stored", Toast.LENGTH_LONG).show();
                }
            }
        });
        getReviewBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getReview();
                loadLastReview();
            }
        });
        updateReviewBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Float rating = ratingBar.getRating();
                String review = reviewText.getText().toString();

                Long reviewID = getStoredReviewId();
                if(reviewID != null){
                    updateReview(rating, review, reviewID);
                } else{
                    Toast.makeText(getActivity(), "No review ID stored", Toast.LENGTH_LONG).show();
                }
            }
        });
        return view;
    }

    private void loadLastReview() {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/user/" + username + "/reviews";

        JsonArrayRequest jsonObjectRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            if (response.length() > 0) {
                                JSONObject lastReview = response.getJSONObject(response.length() - 1);//last review

                                String reviewTextString = lastReview.getString("review");
                                float rating = (float) lastReview.getDouble("rating");
                                long reviewId = lastReview.getLong("id");

                                JSONObject album = lastReview.getJSONObject("album");
                                String albumArtistString = album.getString("artist");
                                String albumTitleString = album.getString("title");
                                String albumYearString = album.getString("releaseYear");

                                reviewText.setText(reviewTextString);
                                ratingBar.setRating(rating);
                                storedReviewId = reviewId;

                                albumArtist.setText(albumArtistString);
                                albumTitle.setText(albumTitleString);
                                albumYear.setText(albumYearString);

                            } else {
                                Toast.makeText(getActivity(), "No reviews found for " + username, Toast.LENGTH_LONG).show();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("GET ERROR", error.toString());
                        Toast.makeText(getActivity(), "Error getting reviews", Toast.LENGTH_LONG).show();
                    }
                });

        Volley.newRequestQueue(getActivity()).add(jsonObjectRequest);
    }

    public void submitReview(String username, Float rating, String review, JSONObject album) {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/reviews/object";
//        String url = "https://a0753cda-211e-4702-9370-aff26a173f34.mock.pstmn.io/user-info/";

        //holds user data
        JSONObject reviewData = new JSONObject();

        try {
            reviewData.put("album", album);
            reviewData.put("username", username);
            reviewData.put("rating", rating);
            reviewData.put("review", review);
        } catch (Exception e) {
            e.printStackTrace();
        }
        //creates a string request with the delete method
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, reviewData,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            String status = response.getString("status");
                            String message = response.getString("message");
                            JSONObject reviewResponse = response.getJSONObject("review");
                            int reviewId = reviewResponse.getInt("id");
                            storedReviewId = (long) reviewId; //store review id

                            Toast.makeText(getActivity(), "Review Submitted! Review ID: " + reviewId, Toast.LENGTH_LONG).show();

                            ratingBar.setRating(0);
                            reviewText.setText("");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("POST ERROR", error.toString());
                        Toast.makeText(getActivity(), "Error submitting review", Toast.LENGTH_LONG).show();
                    }
                });
        Volley.newRequestQueue(getActivity()).add(jsonObjectRequest);
    }

    public Long getStoredReviewId() {
        return storedReviewId;
    }

    public void getReview() {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/user/" + username + "/reviews";
//        String url = "https://a0753cda-211e-4702-9370-aff26a173f34.mock.pstmn.io/user/" + username + "/reviews";

        JsonArrayRequest jsonObjectRequest= new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        try {
                            if(response.length() == 0) {
                                Toast.makeText(getActivity(), "No review found for " + username, Toast.LENGTH_LONG).show();
                            }
                            JSONObject review = response.getJSONObject(0);
                            String reviewTextString = review.getString("review");
                            float rating = (float) review.getDouble("rating");
                            long reviewId = review.getLong("id");
                            JSONObject album = review.getJSONObject("album");
                            String albumArtistString = album.getString("artist");
                            String albumTitleString = album.getString("title");
                            String albumYearString = album.getString("yearReleased");

                            reviewText.setText(reviewTextString);
                            ratingBar.setRating(rating);
                            storedReviewId = reviewId;
                            albumArtist.setText(albumArtistString);
                            albumTitle.setText(albumTitleString);
                            albumYear.setText(albumYearString);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("GET ERROR", error.toString());
                        Toast.makeText(getActivity(), "Error getting review", Toast.LENGTH_LONG).show();
                    }
                });
        // queue for volley
        Volley.newRequestQueue(getActivity()).add(jsonObjectRequest);
    }

    public void deleteReview(String username, Long reviewId) {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/reviews/delete?id=" + reviewId;
//        String url = "https://abf6e75d-2b17-45a6-a3b3-31bcb3b42bde.mock.pstmn.io/reviews/delete?rusername=" + username + "&id=" + reviewId;

        StringRequest stringRequest= new StringRequest(Request.Method.DELETE, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Toast.makeText(getActivity(), "Review Successfully Deleted", Toast.LENGTH_LONG).show();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("DELETE ERROR", error.toString());
                        Toast.makeText(getActivity(), "Error deleting review", Toast.LENGTH_LONG).show();
                    }
                });
        Volley.newRequestQueue(getActivity()).add(stringRequest);
    }

    public void updateReview(Float rating, String review, Long reviewId) {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/reviews/" + reviewId;
//        String url = "https://a0753cda-211e-4702-9370-aff26a173f34.mock.pstmn.io/reviews/" + reviewID;

        //holds user data
        JSONObject reviewData = new JSONObject();
        JSONObject albumData = new JSONObject();
        int releaseYear = Integer.parseInt(albumYear.getText().toString());
        try {
            albumData.put("title", albumTitle.getText().toString());
            albumData.put("artist", albumArtist.getText().toString());
            albumData.put("releaseYear", releaseYear);
            albumData.put("trackCount", 11);
            albumData.put("id", 24);
            reviewData.put("album", albumData);

            reviewData.put("username", username);
            reviewData.put("rating", rating);
            reviewData.put("review", review);
        } catch (Exception e) {
            e.printStackTrace();
        }
        //creates a string request with delete method
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.PUT, url, reviewData,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            String status = response.getString("status");
                            String message = response.getString("message");
                            String updatedResponse = response.getString("review"); //updated review details
                            Toast.makeText(getActivity(), "Review Updated: " + message, Toast.LENGTH_LONG).show();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("PUT ERROR", error.toString());
                        Toast.makeText(getActivity(), "Error updating review", Toast.LENGTH_LONG).show();
                    }
                });
        Volley.newRequestQueue(getActivity()).add(jsonObjectRequest);
    }

    public void getAlbum(String albumArtist, String albumTitle, AlbumFetchCallback callback) {
        String url = "http://coms-3090-021.class.las.iastate.edu:8080/albums/artist/" + albumArtist;

        JsonArrayRequest jsonObjectRequest = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public synchronized void onResponse(JSONArray response) {
                        try {
                            Log.d("AlbumResponse", "Response: " + response.toString());

                            //find correct album
                            for (int i = 0; i < response.length(); ++i) {
                                JSONObject currAlbum = response.getJSONObject(i);
                                if (currAlbum.getString("title").equals(albumTitle)) {
                                    // store album data into album variable
                                    JSONObject albumData = new JSONObject();
                                    albumData.put("id", currAlbum.getString("id"));
                                    albumData.put("title", currAlbum.getString("title"));
                                    albumData.put("artist", currAlbum.getString("artist"));
                                    albumData.put("genre", currAlbum.getString("genre"));
                                    albumData.put("releaseYear", currAlbum.getString("releaseYear"));
                                    albumData.put("trackCount", currAlbum.getString("trackCount"));
                                    callback.onAlbumFetched(albumData); //was the album fetched?
                                    return;
                                }
                            }
                            //error callback if album is not found
                            callback.onError("Album not found");
                        } catch (Exception e) {
                            Log.e("AlbumFetchError", "Error parsing album data: " + e.getMessage());
                            callback.onError("Error parsing album data");
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("AlbumFetchError", "Error fetching album: " + error.toString());
                        callback.onError("Error fetching album: " + error.toString());
                    }
                });
        Volley.newRequestQueue(getActivity()).add(jsonObjectRequest);
    }
}
