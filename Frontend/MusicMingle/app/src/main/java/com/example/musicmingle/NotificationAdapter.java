package com.example.musicmingle;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {

    private List<Notification> notificationList;
    private Context context;

    public NotificationAdapter(Context context, List<Notification> notificationList) {
        this.context = context;
        this.notificationList = notificationList;
    }

    @Override
    public NotificationViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.activity_notification_item, parent, false);
        return new NotificationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(NotificationViewHolder holder, int position) {
        Notification notification = notificationList.get(position);
        holder.notificationTitle.setText(notification.getTitle());
        holder.notificationContent.setText(notification.getContent());
        holder.notificationTimestamp.setText(notification.getTimestamp() != null ? notification.getTimestamp().toString() : "");

        holder.itemView.setOnClickListener(v -> {
            Notification.BackendIntent intentData = notification.getIntent();
            if (intentData != null) {
                String action = intentData.getAction();
                Intent intent = null;

                switch (action) {
                    case "ALBUM_RELEASE":
                        intent = new Intent(context, ViewAlbumsActivity.class);
                        intent.putExtra("albumId", intentData.getId1());
                        intent.putExtra("albumTitle", intentData.getField1());
                        intent.putExtra("artistName", intentData.getField2());
                        break;

                    case "DISCUSSION":
                        intent = new Intent(context, ForumActivity.class);
                        intent.putExtra("postId", intentData.getId1());
                        intent.putExtra("userName", intentData.getField1());
                        break;

                    case "DM":
                        intent = new Intent(context, DirectMessageActivity.class);
                        intent.putExtra("dmId", intentData.getId1());
                        intent.putExtra("senderId", intentData.getId2());
                        intent.putExtra("senderUserName", intentData.getField1());
                        break;
                }

                if (intent != null) {
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return notificationList.size();
    }

    public static class NotificationViewHolder extends RecyclerView.ViewHolder {
        TextView notificationTitle;
        TextView notificationContent;
        TextView notificationTimestamp;

        public NotificationViewHolder(View itemView) {
            super(itemView);
            notificationTitle = itemView.findViewById(R.id.notificationTitle);
            notificationContent = itemView.findViewById(R.id.notificationContent);
            notificationTimestamp = itemView.findViewById(R.id.notificationTimestamp);
        }
    }
}