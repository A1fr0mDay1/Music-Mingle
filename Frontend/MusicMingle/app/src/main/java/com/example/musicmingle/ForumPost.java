package com.example.musicmingle;

import org.json.JSONObject;
import org.json.JSONException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.text.ParseException;
import java.text.DateFormat;
import java.util.Locale;

public class ForumPost {
    private Long id;
    private String content;
    private String postedBy;
    private Date postedAt;

    public static ForumPost fromJson(JSONObject obj) throws JSONException {
        ForumPost post = new ForumPost();
        post.id = obj.getLong("id");
        post.content = obj.getString("content");
        post.postedBy = obj.getString("postedBy");

        try {
            String postedAtStr = obj.getString("postedAt");
            DateFormat df = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSX", Locale.getDefault());
            post.postedAt = df.parse(postedAtStr);
        } catch (ParseException | JSONException e) {
            post.postedAt = new Date(); // fallback
        }

        return post;
    }

    public Long getId() { return id; }
    public String getContent() { return content; }
    public String getPostedBy() { return postedBy; }
    public Date getPostedAt() { return postedAt; }
}