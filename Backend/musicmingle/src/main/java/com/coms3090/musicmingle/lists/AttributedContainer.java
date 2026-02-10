package com.coms3090.musicmingle.lists;

import com.coms3090.musicmingle.UserInfo;
import com.coms3090.musicmingle.albums.AlbumInfo;
import com.coms3090.musicmingle.albums.trackList.Song;
import com.coms3090.musicmingle.reviews.Review;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.persistence.*;


//@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "attributionType")
//@JsonSubTypes({
//        @JsonSubTypes.Type(value = AttributedAlbum.class, name = "ALBUM"),
//        @JsonSubTypes.Type(value = AttributedUser.class, name = "USER"),
//        @JsonSubTypes.Type(value = AttributedReview.class, name = "REVIEW"),
//        @JsonSubTypes.Type(value = AttributedSong.class, name = "SONG"),
//
//
//})
@Entity
public class AttributedContainer {



    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long attributionId;

    @ManyToOne
    private AlbumInfo albumInfo;

    @ManyToOne
    private UserInfo userInfo;

    @ManyToOne
    private Song song;

    @ManyToOne
    private Review review;




    private AttributionType attributionType;
    private String attribution;



    @ManyToOne
    @JsonBackReference
    @JoinColumn(name = "list_id")
    private UserList master;

    public AttributedContainer(String attribution){
        //this.obj = obj;
        this.attribution = attribution;

    }

    //public abstract Object getObj();

    public AttributedContainer(){

    }

    public AttributionType getAttributionType() {
        return attributionType;
    }

    public Long getId(){
        return attributionId;
    }
    public String getAttribution(){ return attribution; }

    public void setAttribution(String attribution){ this.attribution = attribution; }


//    public String specify(){
//        if(specifier == UserInfo.class){
//            return "UserInfo";
//        }
//        if(specifier == Review.class){
//            return "Review";
//        }
//        if(specifier == AlbumInfo.class){
//            return "Album";
//        }
//        if(specifier == Song.class){
//            return "Song";
//        }
//        return "not spec'd";
//    }

    public AttributionType specify(){
        return attributionType;
    }

    public Review getReview() {
        return review;
    }

    public void setReview(Review review) {
        if(attributionType == AttributionType.REVIEW)
            this.review = review;
    }

    public Song getSong() {
        return song;
    }

    public void setSong(Song song) {
        if(attributionType == AttributionType.SONG)
        this.song = song;
    }

    public UserInfo getUserInfo() {
        return userInfo;
    }

    public void setUserInfo(UserInfo userInfo) {
        if(attributionType == AttributionType.USER)
        this.userInfo = userInfo;
    }

    public AlbumInfo getAlbumInfo() {
        return albumInfo;
    }

    public void setAlbumInfo(AlbumInfo albumInfo) {
        if(attributionType == AttributionType.ALBUM)
        this.albumInfo = albumInfo;
    }


    public void setId(Long id){
        this.attributionId = id;
    }

    public boolean equals(AttributedContainer o){
        if(specify().equals(o.specify())){
            if(this.attribution.equals(o.getAttribution())){
                switch(this.attributionType){
                    case REVIEW:
                        if(this.review.getId() == o.getReview().getId()){
                            //System.out.println("[DEBUG] review ID match - true");
                            return true;
                        }
                        //System.out.println("[DEBUG] review ID mismatch - false");
                        return false;
                    case USER:
                        if(this.userInfo.getUsername().equals(o.getUserInfo().getUsername())){
                            //System.out.println("[DEBUG] username match - true");
                            return true;
                        }
                        //System.out.println("[DEBUG] username mismatch - false");
                        return false;
                    case SONG:
                        if(this.song.getId() == o.getSong().getId()){
                            //System.out.println("[DEBUG] song ID match - true");
                            return true;
                        }
                        //System.out.println("[DEBUG] song ID mismatch - false");
                        return false;
                    case ALBUM:
                        if(this.albumInfo.getId() == o.getAlbumInfo().getId()){
                            //System.out.println("[DEBUG] album ID match - true");
                            return true;
                        }
                        //System.out.println("[DEBUG] album ID mismatch - false");
                        return false;
                }
            }
            //System.out.println("[DEBUG] attribution mismatch - false");
            return false;
        }
        //System.out.println("[DEBUG] enum mismatch - false");
        return false;
//        return (specify().equals(o.specify()) && this.attribution.equals(o.getAttribution()) && (
//                (specify() == AttributionType.ALBUM && this.albumInfo.equals(o.getAlbumInfo())) ||
//                        (specify() == AttributionType.USER && this.userInfo.equals(o.getUserInfo())) ||
//                        (specify() == AttributionType.REVIEW && this.review.equals(o.getReview())) ||
//                        (specify() == AttributionType.SONG && this.song.equals(o.getSong()))));
    }

    public void replaceWith(AttributedContainer attributedContainer){
        this.attribution = attributedContainer.getAttribution();
        this.attributionType = attributedContainer.getAttributionType();
        this.albumInfo = null;
        this.review = null;
        this.userInfo = null;
        this.song = null;
        switch(attributionType){
            case ALBUM:
                this.albumInfo = attributedContainer.getAlbumInfo();
                break;
            case REVIEW:
                this.review = attributedContainer.getReview();
                break;
            case USER:
                this.userInfo = attributedContainer.getUserInfo();
                break;
            case SONG:
                this.song = attributedContainer.getSong();
        }

    }

    public UserList getMaster() {
        return master;
    }

    public void setMaster(UserList master) {
        this.master = master;
    }

    public void setAttributionType(AttributionType attributionType) {
        this.attributionType = attributionType;
    }

}
