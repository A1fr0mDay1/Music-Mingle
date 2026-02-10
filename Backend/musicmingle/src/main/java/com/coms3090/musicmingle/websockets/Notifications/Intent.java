package com.coms3090.musicmingle.websockets.Notifications;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

@Entity
public class Intent {

    public Intent() {

    }

    public enum Action{
        FEED,
        DM,
        ALBUM_RELEASE,
        ALBUM_REVIEW,
        DISCUSSION
    }
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long id1;
    private Long id2;
    private String field1;
    private String field2;   
    private Action action;


    @JsonBackReference
    @OneToOne(mappedBy = "intent", cascade = CascadeType.ALL)
    private Notification notification;

    public Intent(Long id1, Long id2, String field1, String field2, Action action){
        this.id1 = id1;
        this.id2 = id2;
        this.field1 = field1;
        this.field2 = field2;
        this.action = action;
    }

    public Action getAction(){return action;}
    
    public void setAction(Action action){this.action = action;}

    public Long getId1(){return id1;}
    
    public void setId1(Long id1){this.id1 = id1;}

    public Long getId2(){return id2;}
    
    public void setId2(Long id2){this.id2 = id2;}

    public String getField1(){return field1;}
    
    public void setField1(String field1){this.field1 = field1;}

    public String getField2(){return field2;}
    
    public void setField2(String field2){this.field2 = field2;}

    public Long getId(){return id;}

    public void setId(Long id){this.id = id;}

    public Notification getNotification() {
        return notification;
    }

    public void setNotification(Notification notification) {
        this.notification = notification;
    }
}
