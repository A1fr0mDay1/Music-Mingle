package com.example.musicmingle;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URI;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NotificationWebSocketService extends Service {

    private WebSocketClient webSocketClient;
    private static final String CHANNEL_ID = "notification_channel";
    private static final int NOTIFICATION_ID = 1;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && "CONNECT".equals(intent.getAction())) {
            String url = intent.getStringExtra("url");
            connectWebSocket(url);
        }
        return START_STICKY;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (webSocketClient != null) {
            webSocketClient.close();
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void connectWebSocket(String url) {
        try {
            URI serverUri = URI.create(url);
            webSocketClient = new WebSocketClient(serverUri) {
                @Override
                public void onOpen(ServerHandshake handshakedata) {
                    Log.d("WebSocket", "Connected");
                }

                @Override
                public void onMessage(String message) {
                    try {
                        Log.d("WebSocket", "Message received: " + message);
                        JSONObject json = new JSONObject(message);
                        JSONObject intent = json.getJSONObject("intent");
                        String action = intent.getString("action");
                        handleNotification(json, action);
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Log.e("WebSocket", "JSON parsing error: " + e.getMessage());
                    }
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    Log.d("WebSocket", "Closed: " + reason);
                }

                @Override
                public void onError(Exception ex) {
                    Log.e("WebSocket", "Error: " + ex.getMessage());
                }
            };
            webSocketClient.connect();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void handleNotification(JSONObject json, String action) throws JSONException {
        Intent intent = new Intent(this, NotificationListActivity.class);
        PendingIntent pendingIntent;

        Notification notificationModel = parseNotification(json);

        if (notificationModel.getIntent() != null) {
            Notification.BackendIntent backendIntent = notificationModel.getIntent();
            switch (backendIntent.getAction()) {
                case "ALBUM_RELEASE":
                    intent = new Intent(this, ViewAlbumsActivity.class);
                    intent.putExtra("albumId", backendIntent.getId1());
                    intent.putExtra("albumTitle", backendIntent.getField1());
                    intent.putExtra("artistName", backendIntent.getField2());
                    break;
                case "DISCUSSION":
                    intent = new Intent(this, ForumActivity.class);
                    intent.putExtra("postId", backendIntent.getId1());
                    intent.putExtra("userName", backendIntent.getField1());
                    break;
                case "DM":
                    intent = new Intent(this, DirectMessageActivity.class);
                    intent.putExtra("dmId", backendIntent.getId1());
                    intent.putExtra("senderId", backendIntent.getId2());
                    intent.putExtra("senderUserName", backendIntent.getField1());
                    break;
            }
        }

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification_foreground)
                .setContentTitle(notificationModel.getTitle())
                .setContentText(notificationModel.getContent())
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            notificationManager.notify((int) System.currentTimeMillis(), builder.build());
        }
    }

    private Notification parseNotification(JSONObject json) throws JSONException {
        Notification notif = new Notification();
        notif.setId(json.getLong("id"));
        notif.setTitle(json.getString("title"));
        notif.setContent(json.getString("content"));

        try {
            String rawTimestamp = json.getString("timestamp");
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy, hh:mm:ss a", Locale.US);
            Date parsedDate = sdf.parse(rawTimestamp);
            notif.setTimestamp(parsedDate);
        } catch (Exception e) {
            Log.e("NotificationParse", "Failed to parse timestamp: " + json.optString("timestamp"));
            notif.setTimestamp(new Date()); // fallback
        }

        notif.setIsSent(Boolean.parseBoolean(json.getString("isSent")));
        notif.setUsername(json.getString("username"));

        Notification.BackendIntent intent = new Notification.BackendIntent();
        JSONObject intentJson = json.getJSONObject("intent");
        intent.setId(intentJson.getLong("id"));
        intent.setId1(intentJson.getLong("id1"));
        intent.setId2(intentJson.getLong("id2"));
        intent.setField1(intentJson.getString("field1"));
        intent.setField2(intentJson.getString("field2"));
        intent.setAction(intentJson.getString("action"));

        notif.setIntent(intent);
        return notif;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Notification Channel",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Channel for WebSocket notifications");

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}