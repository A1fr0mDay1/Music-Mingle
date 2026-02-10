// BlockRequestDTO.java
package com.coms3090.musicmingle.Segregation;

public class BlockRequestDTO {
    private String blockerUsername;
    private String blockedUsername;

    // Default constructor required for JSON deserialization
    public BlockRequestDTO() {
    }

    // Getters and setters
    public String getBlockerUsername() {
        return blockerUsername;
    }

    public void setBlockerUsername(String blockerUsername) {
        this.blockerUsername = blockerUsername;
    }

    public String getBlockedUsername() {
        return blockedUsername;
    }

    public void setBlockedUsername(String blockedUsername) {
        this.blockedUsername = blockedUsername;
    }
}