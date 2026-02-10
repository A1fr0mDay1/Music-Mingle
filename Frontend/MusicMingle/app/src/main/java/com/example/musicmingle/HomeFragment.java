package com.example.musicmingle;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;


public class HomeFragment extends Fragment {
    private Button forumBtn, threadBtn, musicPreviewBtn, notificationBtn, threadListBtn, lyricsBtn, recommendationsBtn;
    private String username;
    private String categoryId = "1"; // default

    private ForumWebSocketManager forumSocketManager;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        forumBtn = view.findViewById(R.id.forum_btn);
        threadBtn = view.findViewById(R.id.thread_list_btn);
        musicPreviewBtn = view.findViewById(R.id.musicPreviewBtn);
        notificationBtn = view.findViewById(R.id.notification_btn);
        threadListBtn = view.findViewById(R.id.thread_list_btn);
        lyricsBtn = view.findViewById(R.id.lyricsBtn);
        recommendationsBtn = view.findViewById(R.id.recommendationsBtn);

        // retrieve username from arguments
        Bundle args = getArguments();
        if (args != null) {
            username = args.getString("USERNAME");
            Log.d("HomeFragment", "USERNAME received: " + username);
        } else {
            Log.w("HomeFragment", "No arguments received.");
        }

        forumSocketManager = new ForumWebSocketManager(username, new ForumListener() {
            @Override
            public void onMessageReceived(String message) {
                Log.d("ForumSocket", "Message: " + message);
            }

            @Override
            public void onError(String error) {
                Log.e("ForumSocket", "Error: " + error);
            }
        });
        forumSocketManager.connect();

        forumBtn.setOnClickListener(v -> {
            Intent serviceIntent = new Intent(requireActivity(), WebSocketService.class);
            serviceIntent.setAction("CONNECT");
            serviceIntent.putExtra("url", "ws://coms-3090-021.class.las.iastate.edu:8080/forum/" + username);
            serviceIntent.putExtra("key", "discussionWall");
            requireActivity().startService(serviceIntent);

            Intent intent = new Intent(requireActivity(), ForumActivity.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });

        forumBtn.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), ForumActivity.class);
            intent.putExtra("USERNAME", username);
            intent.putExtra("ENTRY_TYPE", "ADD");
            startActivity(intent);
        });

        threadListBtn.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), ForumActivity.class);
            intent.putExtra("USERNAME", username);
            intent.putExtra("ENTRY_TYPE", "BROWSE");
            startActivity(intent);
        });

        musicPreviewBtn.setOnClickListener(v -> {
            Intent intent = new Intent(requireActivity(), MusicPreviewActivity.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });

        if (notificationBtn != null) {
            notificationBtn.setOnClickListener(v -> {
                Intent intent = new Intent(requireActivity(), NotificationListActivity.class);
                intent.putExtra("USERNAME", username);
                startActivity(intent);
            });
        }
        musicPreviewBtn.setOnClickListener(v -> {
            Intent intent = new Intent(requireActivity(), LyricsActivity.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });

        lyricsBtn.setOnClickListener(v -> {
            Intent intent = new Intent(requireActivity(), LyricsActivity.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });


        recommendationsBtn.setOnClickListener(v -> {
            Intent intent = new Intent(requireActivity(), RecommendationActivity.class);
            intent.putExtra("userId", username);
            startActivity(intent);
        });

//        if (newThreadBtn != null) {
//            newThreadBtn.setOnClickListener(v -> {
//                try {
//                    String threadTitle = "Test Thread";
//                    String initialPostContent = "This is a test post.";
//
//                    JSONObject msg = new JSONObject();
//                    msg.put("type", "NEW_THREAD");
//
//                    JSONObject data = new JSONObject();
//                    data.put("categoryId", categoryId);
//                    data.put("title", threadTitle);
//                    data.put("content", initialPostContent);
//
//                    msg.put("data", data);
//
//                    forumSocketManager.sendMessage(msg.toString());
//                    Log.d("HomeFragment", "NEW_THREAD message sent: " + msg.toString());
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                }
//            });
//        }

        return view;
    }
}