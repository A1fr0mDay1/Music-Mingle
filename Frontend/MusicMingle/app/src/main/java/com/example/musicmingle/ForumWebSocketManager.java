package com.example.musicmingle;

import android.util.Log;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import java.net.URI;

public class ForumWebSocketManager {

    private WebSocketClient webSocketClient;
    private final String username;
    private final ForumListener listener;

    public ForumWebSocketManager(String username, ForumListener listener) {
        this.username = username;
        this.listener = listener;
    }

    public void connect() {
        URI uri = URI.create("ws://coms-3090-021.class.las.iastate.edu:8080/forum/" + username);

        webSocketClient = new WebSocketClient(uri) {
            @Override
            public void onOpen(ServerHandshake handshakedata) {
                Log.d("WebSocket", "Connected");
            }

            @Override
            public void onMessage(String message) {
                listener.onMessageReceived(message);
            }

            @Override
            public void onClose(int code, String reason, boolean remote) {
                Log.d("WebSocket", "Closed: " + reason);
            }

            @Override
            public void onError(Exception ex) {
                listener.onError(ex.getMessage());
            }
        };
        webSocketClient.connect();
    }

    public void sendMessage(String message) {
        if (webSocketClient != null && webSocketClient.isOpen()) {
            webSocketClient.send(message);
        }
    }

    public void disconnect() {
        if (webSocketClient != null) {
            webSocketClient.close();
        }
    }
}
