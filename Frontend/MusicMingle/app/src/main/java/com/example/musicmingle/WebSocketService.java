package com.example.musicmingle;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.IBinder;
import android.util.Log;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

public class WebSocketService extends Service {

    private static final String TAG = "WebSocketService";
    // key to WebSocketClient obj mapping - for multiple WebSocket connections
    private final Map<String, WebSocketClient> webSockets = new HashMap<>();


    public WebSocketService() {}

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String action = intent.getAction();
            if ("CONNECT".equals(action)) {
                String url = intent.getStringExtra("url");      // eg, "ws://localhost:8080/chat/1/uname"
                String key = intent.getStringExtra("key");      // eg, "chat1" - refer to MainActivity where this Intent was called
                connectWebSocket(key, url);                           // Initialize WebSocket connection
            } else if ("DISCONNECT".equals(action)) {
                String key = intent.getStringExtra("key");
                disconnectWebSocket(key);
            }
        }
        return START_STICKY;
    }

    @Override
    public void onCreate() {    // Register BroadcastReceiver to listen for messages from Activities
        super.onCreate();
        LocalBroadcastManager
                .getInstance(this)
                .registerReceiver(messageReceiver, new IntentFilter("SendWebSocketMessage"));
    }

    @Override
    public void onDestroy() {   // Close WebSocket connection to prevent memory leaks
        super.onDestroy();
        for (WebSocketClient client : webSockets.values()) {
            client.close();
        }
        LocalBroadcastManager.getInstance(this).unregisterReceiver(messageReceiver);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    // Initialize WebSocket client and define callback for message reception
    private void connectWebSocket(String key, String url) {
        try {
            URI serverUri = URI.create(url);
            WebSocketClient webSocketClient = new WebSocketClient(serverUri) {
                @Override
                public void onOpen(ServerHandshake handshakedata) {
                    Log.d(TAG, "[" + key + "] Connected");
                }

                @Override
                public void onMessage(String message) {
                    Log.d(TAG, "[" + key + "] Received from WebSocket: " + message);
                    try {
                        Intent intent = new Intent("WebSocketMessageReceived");
                        intent.putExtra("key", key);
                        intent.putExtra("message", message);
                        LocalBroadcastManager.getInstance(getApplicationContext()).sendBroadcast(intent);
                    } catch (Exception e) {
                        Log.e(TAG, "[" + key + "] Error broadcasting message: " + e.getMessage(), e);
                    }
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    Log.d(TAG, "[" + key + "] Closed. Code: " + code + ", Reason: " + reason + ", Remote: " + remote);
                }

                @Override
                public void onError(Exception ex) {
                    Log.e(TAG, "[" + key + "] Error: " + ex.getMessage(), ex);
                }
            };

            webSocketClient.connect();              // connect to the websocket
            webSockets.put(key, webSocketClient);   // add this instance to the mapping

        } catch (IllegalArgumentException e) {
            Log.e(TAG, "[" + key + "] Error creating URI for URL: " + url + ". " + e.getMessage(), e);
            e.printStackTrace();
        } catch (Exception e) {
            Log.e(TAG, "[" + key + "] Error connecting WebSocket to URL: " + url + ". " + e.getMessage(), e);
            e.printStackTrace();
        }
    }

    // Listen to the messages from Activities
    // Send the message to its designated Websocket connection
    private BroadcastReceiver messageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String key = intent.getStringExtra("key");
            String message = intent.getStringExtra("message");
            Log.d(TAG, "Received from Activity: Key=" + key + ", Message=" + message);
            WebSocketClient webSocket = webSockets.get(key);
            if (webSocket != null && webSocket.isOpen()) { // Check if WebSocket is open before sending
                try {
                    webSocket.send(message);
                    Log.d(TAG, "Sent to WebSocket: Key=" + key + ", Message=" + message);
                } catch (Exception e) {
                    Log.e(TAG, "[" + key + "] Error sending message to WebSocket: " + e.getMessage(), e);
                }
            } else {
                Log.w(TAG, "[" + key + "] WebSocket is not connected or not open. Cannot send message: " + message);
            }
        }
    };

    private void disconnectWebSocket(String key) {
        if (webSockets.containsKey(key)) {
            try {
                webSockets.get(key).close();
                Log.d(TAG, "[" + key + "] Disconnected WebSocket.");
            } catch (Exception e) {
                Log.e(TAG, "[" + key + "] Error closing WebSocket: " + e.getMessage(), e);
            }
        }
    }
}

