// ForumMessage.java
package com.coms3090.musicmingle.discussion;

import java.util.HashMap;
import java.util.Map;

public class ForumMessage {
    private String type;
    private Map<String, String> data = new HashMap<>();

    // Getters and setters
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Map<String, String> getData() {
        return data;
    }

    public void setData(Map<String, String> data) {
        this.data = data;
    }
}