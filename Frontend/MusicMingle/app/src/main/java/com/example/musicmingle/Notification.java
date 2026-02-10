package com.example.musicmingle;

import java.net.URL;
import java.util.Date;

public class Notification {
    Long id;
    private String title;
    private String content;
    private URL imageURL;
    private BackendIntent intent;
    private Date timestamp;
    private boolean isSent;
    private String username;

    public Notification(String title, String content, URL imageURL, BackendIntent intent, Date timestamp, String username) {
        this.title = title;
        this.content = content;
        this.imageURL = imageURL;
        this.intent = intent;
        this.timestamp = timestamp;
        this.username = username;
        this.isSent = false;
    }

    public Notification() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getImageURL() {
        return imageURL != null ? imageURL.toString() : null;
    }

    public void setImageURL(URL imageURL) {
        this.imageURL = imageURL;
    }

    public BackendIntent getIntent() { return intent; }
    public void setIntent(BackendIntent intent) { this.intent = intent; }

    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }

    public boolean getIsSent() { return isSent; }
    public void setIsSent(boolean sent) { this.isSent = sent; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public static class BackendIntent {
        private Long id;
        private Long id1;
        private Long id2;
        private String field1;
        private String field2;
        private String action;

        public BackendIntent() {}

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public Long getId1() { return id1; }
        public void setId1(Long id1) { this.id1 = id1; }

        public Long getId2() { return id2; }
        public void setId2(Long id2) { this.id2 = id2; }

        public String getField1() { return field1; }
        public void setField1(String field1) { this.field1 = field1; }

        public String getField2() { return field2; }
        public void setField2(String field2) { this.field2 = field2; }

        public String getAction() { return action; }
        public void setAction(String action) { this.action = action; }
    }
}