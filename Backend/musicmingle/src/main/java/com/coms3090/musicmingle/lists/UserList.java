package com.coms3090.musicmingle.lists;

import com.coms3090.musicmingle.UserInfo;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.persistence.*;
import kotlin.collections.ArrayDeque;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;



@Entity
public class UserList {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long listId;

    @ManyToOne
    private UserInfo user;

    private String title;

    private String description;

    // userlists contain four possible things: review, album, song, user.
    @OneToMany(mappedBy = "master", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<AttributedContainer> contents;

    private Date created;

    private Date lastModified;

    public UserList(){

    }
    public UserList(UserInfo user, String listTitle, List<AttributedContainer> contents, String listDescription){
        this.user = user;
        this.title = listTitle;
        this.contents = contents == null ? new ArrayList<AttributedContainer>() : contents;
        this.description = listDescription == null ? "" : listDescription;
        created = new Date();
        lastModified = new Date();
    }

    public Long getId() {
        return listId;
    }

    public void setId(Long id) {
        this.listId = id;
    }

    public UserInfo getUser() {
        return user;
    }

    public void setUser(UserInfo user) {
        this.user = user;
    }

    public List<AttributedContainer> getContents() {
        return contents;
    }

    public void setContents(List<AttributedContainer> contents) {
        this.contents = contents;
        if (this.contents != null) {
            for (AttributedContainer container : this.contents) {
                container.setMaster(this);
            }
        }
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

    public String getListTitle() {
        return title;
    }

    public void setListTitle(String listTitle) {
        this.title = listTitle;
    }

    public Date getLastModified() {
        return lastModified;
    }

    public String getListDescription() {
        return description;
    }

    public void setListDescription(String listDescription) {
        this.description = listDescription;
    }

    public void modify() {
        lastModified = new Date();
    }


}
