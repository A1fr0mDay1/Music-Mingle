// UpdateRoleDTO.java
package com.coms3090.musicmingle.Segregation;

import com.coms3090.musicmingle.UserInfo;

public class UpdateRoleDTO {
    private String adminUsername;
    private UserInfo.UserRole newRole;

    // Getters and setters
    public String getAdminUsername() {
        return adminUsername;
    }

    public void setAdminUsername(String adminUsername) {
        this.adminUsername = adminUsername;
    }

    public UserInfo.UserRole getNewRole() {
        return newRole;
    }

    public void setNewRole(UserInfo.UserRole newRole) {
        this.newRole = newRole;
    }
}