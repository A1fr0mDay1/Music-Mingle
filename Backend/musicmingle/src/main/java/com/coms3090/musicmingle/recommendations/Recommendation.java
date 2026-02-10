package com.coms3090.musicmingle.recommendations;

import com.coms3090.musicmingle.UserInfo;
import com.coms3090.musicmingle.albums.AlbumInfo;
import jakarta.persistence.*;

import java.util.Date;
import java.util.List;

@Entity
public class Recommendation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


//    @OneToMany
//    @JoinColumn(name="recs")
    @ManyToMany
    private List<AlbumInfo> recList;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "user", referencedColumnName = "username")
    private UserInfo user;

    private Date date;

    public Recommendation(){}

    public Long getId(){ return id; }

    public void setId(Long id){ this.id = id;}


    public List<AlbumInfo> getRecList(){ return recList; }

    public void setRecList(List<AlbumInfo> recList){ this.recList = recList; }

    public UserInfo getUser(){ return user; }

    public void setUser(UserInfo user){ this.user = user; }

    public Date getDate(){ return date; }

    public void setDate(Date date){this.date = date;}

}
