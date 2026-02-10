package com.example.musicmingle;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ForumAdapter extends RecyclerView.Adapter<ForumAdapter.ThreadViewHolder> {

    private ArrayList<ForumThread> threadList;
    private OnThreadClickListener clickListener;

    public interface OnThreadClickListener {
        void onThreadClick(ForumThread thread);
    }

    public ForumAdapter(ArrayList<ForumThread> threadList, OnThreadClickListener clickListener) {
        this.threadList = threadList;
        this.clickListener = clickListener;
    }

    @Override
    public ThreadViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_thread_forum, parent, false);
        return new ThreadViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ThreadViewHolder holder, int position) {
        ForumThread thread = threadList.get(position);
        holder.titleText.setText(thread.getTitle());
        holder.creatorText.setText("By: " + thread.getCreatedBy());
        holder.createdAtText.setText(thread.getCreatedAt());

        holder.itemView.setOnClickListener(v -> clickListener.onThreadClick(thread));
    }

    @Override
    public int getItemCount() {
        return threadList.size();
    }

    static class ThreadViewHolder extends RecyclerView.ViewHolder {
        TextView titleText, creatorText, createdAtText;

        ThreadViewHolder(View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.threadTitleText);
            creatorText = itemView.findViewById(R.id.threadCreatorText);
            createdAtText = itemView.findViewById(R.id.threadCreatedAtText);
        }
    }
}