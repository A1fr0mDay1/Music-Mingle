package com.example.musicmingle;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

public class DirectMessageActivity extends AppCompatActivity {

    private LinearLayout messageContainer;
    private ScrollView scrollView;
    private EditText inputField;
    private ImageButton sendButton;

    private String recipientUser;
    private String loggedInUser;
    private WebSocketClient webSocketClient;
    // Store message bubble views keyed by their message ID.
    private final Map<String, View> messageViews = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_direct_message);

        messageContainer = findViewById(R.id.message_container);
        scrollView = findViewById(R.id.message_scroll);
        inputField = findViewById(R.id.input_message);
        sendButton = findViewById(R.id.msg_send_button);

        recipientUser = getIntent().getStringExtra("recipientUser");
        SharedPreferences prefs = getSharedPreferences("MusicMinglePrefs", MODE_PRIVATE);
        loggedInUser = prefs.getString("loggedInUser", null);

        connectWebSocket();

        // When sending a DM, we append a marker with the recipient's name.
        sendButton.setOnClickListener(v -> {
            String msg = inputField.getText().toString().trim();
            if (!msg.isEmpty() && webSocketClient != null && webSocketClient.isOpen()) {
                // Append the marker to allow filtering later (client‐only workaround)
                String modifiedMessage = "@" + recipientUser + " " + msg + " #DM#" + recipientUser;
                webSocketClient.send(modifiedMessage);
                inputField.setText("");
            } else {
                Toast.makeText(this, "Unable to send message. Connection not available.", Toast.LENGTH_SHORT).show();
            }
        });

        TextView backButton = findViewById(R.id.back_button);
        backButton.setOnClickListener(v -> finish());
    }

    private void connectWebSocket() {
        try {
            URI uri = new URI("ws://coms-3090-021.class.las.iastate.edu:8080/chat/" + loggedInUser);
            webSocketClient = new WebSocketClient(uri) {
                @Override
                public void onOpen(ServerHandshake handshakedata) {
                    Log.d("DM", "WebSocket connected");
                }

                @Override
                public void onMessage(String message) {
                    Log.d("WEBSOCKET_RAW_MESSAGE", "Received: " + message);
                    runOnUiThread(() -> handleMessage(message));
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    Log.d("DM", "WebSocket closed: " + reason);
                    attemptReconnect();
                }

                @Override
                public void onError(Exception ex) {
                    Log.e("DM", "WebSocket error", ex);
                    runOnUiThread(() ->
                            Toast.makeText(DirectMessageActivity.this, "WebSocket error: " + ex.getMessage(), Toast.LENGTH_LONG).show()
                    );
                    attemptReconnect();
                }
            };
            webSocketClient.connect();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void attemptReconnect() {
        if (!isFinishing()) {
            new Handler(Looper.getMainLooper()).postDelayed(this::connectWebSocket, 3000);
        }
    }

    private void handleMessage(String message) {
        // If the received message does not contain "[DM]", assume it's a chat history block.
        if (!message.contains("[DM]")) {
            String[] historyLines = message.split("\n");
            for (String line : historyLines) {
                if (!line.trim().isEmpty()) {
                    // Expected format: "sender: messageContent"
                    String[] parts = line.split(": ", 2);
                    if (parts.length == 2) {
                        String sender = parts[0].trim();
                        String content = parts[1].trim();
                        // For messages from you, only include if the content contains the DM marker with recipient.
                        if (sender.equals(recipientUser) ||
                                (sender.equals(loggedInUser) && content.contains("#DM#" + recipientUser))) {

                            // Remove the DM marker before displaying.
                            content = content.replace(" #DM#" + recipientUser, "");
                            String displayText = "[DM] " + sender + ": " + content;

                            View view = getLayoutInflater().inflate(R.layout.chat_bubble, messageContainer, false);
                            TextView text = view.findViewById(R.id.message_text);
                            text.setText(displayText);

                            // History messages don't support editing/deleting.
                            LinearLayout actionButtons = view.findViewById(R.id.action_buttons);
                            actionButtons.setVisibility(View.GONE);
                            TextView readReceipt = view.findViewById(R.id.read_receipt);
                            if (readReceipt != null) {
                                readReceipt.setVisibility(View.GONE);
                            }
                            messageContainer.addView(view);
                        }
                    }
                }
            }
            scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));
            return;
        }

        // Processing live DM messages that include "[DM]"
        String body = message;
        String messageId;
        if (message.contains("#MSG_ID#")) {
            String[] parts = message.split("#MSG_ID#", 2);
            body = parts[0];
            messageId = parts[1];
        } else {
            messageId = null;
        }

        // Remove any appended DM marker from the displayed message.
        body = body.replace(" #DM#" + recipientUser, "");

        // Determine if the message is from you or the recipient.
        boolean isFromMe = body.startsWith("[DM] " + loggedInUser + ":");
        boolean isFromThem = body.startsWith("[DM] " + recipientUser + ":");

        if (!isFromMe && !isFromThem) return;

        View view = getLayoutInflater().inflate(R.layout.chat_bubble, messageContainer, false);
        LinearLayout actionButtons = view.findViewById(R.id.action_buttons);
        TextView text = view.findViewById(R.id.message_text);
        text.setText(body);

        TextView readReceipt = view.findViewById(R.id.read_receipt);
        if (readReceipt != null) {
            readReceipt.setText("");
        }

        if (messageId != null) {
            messageViews.put(messageId, view);
            // For messages from the other party, notify the server that the message was read.
            if (isFromThem) {
                webSocketClient.send("#READ#" + messageId);
            }

            // For your own messages, show edit and delete buttons.
            if (isFromMe) {
                actionButtons.setVisibility(View.VISIBLE);
                Button editBtn = view.findViewById(R.id.edit_button);
                Button deleteBtn = view.findViewById(R.id.delete_button);

                editBtn.setOnClickListener(v -> promptEditMessage(messageId));
                deleteBtn.setOnClickListener(v -> {
                    if (webSocketClient != null && webSocketClient.isOpen()) {
                        webSocketClient.send("#DELETE#" + messageId);
                        View msgView = messageViews.get(messageId);
                        if (msgView != null) {
                            messageContainer.removeView(msgView);
                            messageViews.remove(messageId);
                        }
                    } else {
                        Toast.makeText(DirectMessageActivity.this, "Connection not available", Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                actionButtons.setVisibility(View.GONE);
            }
        } else {
            actionButtons.setVisibility(View.GONE);
        }

        messageContainer.addView(view);
        scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));
    }

    private void promptEditMessage(String messageId) {
        EditText input = new EditText(this);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Message")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newText = input.getText().toString().trim();
                    if (!newText.isEmpty() && webSocketClient != null && webSocketClient.isOpen()) {
                        // Optimistically update the UI.
                        View msgView = messageViews.get(messageId);
                        if (msgView != null) {
                            TextView text = msgView.findViewById(R.id.message_text);
                            if (text != null) {
                                text.setText(newText + " (edited)");
                            }
                        }
                        webSocketClient.send("#EDIT#" + messageId + "###" + newText);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        if (webSocketClient != null) {
            webSocketClient.close();
        }
        super.onDestroy();
    }
}
