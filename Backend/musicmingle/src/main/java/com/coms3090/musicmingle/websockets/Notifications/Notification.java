package com.coms3090.musicmingle.websockets.Notifications;

import java.net.URL;
import java.util.Date;


import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

@Entity
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    private String title;
    private String content;
    private URL imageURL;
    @OneToOne//(cascade = CascadeType.ALL)
    @JoinColumn(name = "intent_id", referencedColumnName = "id")
    @JsonManagedReference
    private Intent intent;
    private Date timestamp;
    private boolean isSent;
    private String username;

    public Notification(){

    }

    public Notification(String title, String content, URL imageURL, Intent action, Date timestamp, String username){
        this.title = title;
        this.content = content;
        this.imageURL = imageURL;
        this.intent = action;
        this.timestamp = timestamp;
        this.username = username;
        isSent = false;
    }

    public Notification(String title, String content, URL imageURL, Intent intent, String username){
        this.title = title;
        this.content = content;
        this.imageURL= imageURL;
        this.intent = intent;
        this.timestamp = new Date();
        this.username = username;
        isSent = false;
    }

    public String getTitle(){return title;}
    
    public void setTitle(String title){this.title = title;}

    public String getContent(){return content;}
    
    public void setContent(String content){this.content = content;}

    public URL getImageURL(){return imageURL;}
    
    public void setImageURL(URL url){this.imageURL = url;}

    public Date getTimestamp(){return timestamp;}
    
    public void setTimestamp(Date timestamp){this.timestamp = timestamp;}

    public Intent getIntent(){return intent;}

    public void setIntent(Intent intent){this.intent = intent;}

    public boolean getIsSent(){return isSent;}

    public void setIsSent(boolean state){isSent = state;}

    public Long getId(){return id;}

    public void setId(Long id){this.id = id;}

    public String getUsername(){return username;}

    public void setUsername(String username){this.username = username;}
}