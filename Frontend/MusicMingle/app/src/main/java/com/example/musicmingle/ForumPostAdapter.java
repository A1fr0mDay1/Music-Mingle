package com.example.musicmingle;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;


import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;

public class ForumPostAdapter extends RecyclerView.Adapter<ForumPostAdapter.PostViewHolder> {

    private ArrayList<ForumPost> postList;
    private String currentUsername;
    private OnEditPostListener editListener;
    private OnDeletePostListener deleteListener;

    public interface OnEditPostListener {
        void onEdit(ForumPost post, String newContent);
    }

    public interface OnDeletePostListener {
        void onDelete(ForumPost post);
    }

    public ForumPostAdapter(ArrayList<ForumPost> postList, String currentUsername, OnEditPostListener editListener, OnDeletePostListener deleteListener) {
        this.postList = postList;
        this.currentUsername = currentUsername;
        this.editListener = editListener;
        this.deleteListener = deleteListener;
    }

    @Override
    public PostViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_forum_post, parent, false);
        return new PostViewHolder(view);
    }

    @Override
    public void onBindViewHolder(PostViewHolder holder, int position) {
        ForumPost post = postList.get(position);
        holder.contentText.setText(post.getContent());
        holder.usernameText.setText("By: " + post.getPostedBy());

        if (post.getPostedAt() != null) {
            SimpleDateFormat formatter = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
            holder.dateText.setText(formatter.format(post.getPostedAt()));
        } else {
            holder.dateText.setText("Unknown date");
        }

        holder.editButton.setOnClickListener(v -> showEditDialog(v.getContext(), post));
        holder.deleteButton.setOnClickListener(v -> deleteListener.onDelete(post));
    }

    private void showEditDialog(Context context, ForumPost post) {
        EditText input = new EditText(context);
        input.setText(post.getContent());

        new AlertDialog.Builder(context)
                .setTitle("Edit Post")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newContent = input.getText().toString().trim();
                    if (!newContent.isEmpty()) {
                        editListener.onEdit(post, newContent);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return postList.size();
    }

    static class PostViewHolder extends RecyclerView.ViewHolder {
        TextView usernameText, contentText, dateText;
        TextView editButton, deleteButton;

        PostViewHolder(View itemView) {
            super(itemView);
            usernameText = itemView.findViewById(R.id.postAuthorText);
            contentText = itemView.findViewById(R.id.postContentText);
            dateText = itemView.findViewById(R.id.postDateText);
            editButton = itemView.findViewById(R.id.editPostButton);
            deleteButton = itemView.findViewById(R.id.deletePostButton);
        }
    }
}