package com.coms3090.musicmingle.lists;

import com.coms3090.musicmingle.UserInfo;

public class UserListRequest {

    private UserInfo user;

    private String title;

    private String description;

    public UserListRequest(){}

    public UserListRequest(UserInfo user, String title, String description){
        this.user = user;
        this.title = title;
        this.description = description;
    }

    public UserInfo getUser() {
        return user;
    }

    public void setUser(UserInfo user) {
        this.user = user;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
