package com.example.musicmingle;

public interface ForumListener {
    void onMessageReceived(String message);
    void onError(String error);
}
