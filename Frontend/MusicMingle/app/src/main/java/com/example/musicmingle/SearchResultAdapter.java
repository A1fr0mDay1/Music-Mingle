package com.example.musicmingle;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class SearchResultAdapter extends RecyclerView.Adapter<SearchResultAdapter.ViewHolder> {
    private final List<String> songTitles;
    private final List<String> songIds;

    // notify lyrics activity when a song is selected
    private final OnSongClickListener listener;

    // click handling
    public interface OnSongClickListener {
        void onSongClick(String songId);
    }

    public SearchResultAdapter(List<String> songTitles, List<String> songIds, OnSongClickListener listener) {
        this.songTitles = songTitles;
        this.songIds = songIds;
        this.listener = listener;
    }

    // list item layout
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_1, parent, false);
        return new ViewHolder(v);
    }

    // bind song title and set up click listener
    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        holder.textView.setText(songTitles.get(position));
        holder.itemView.setOnClickListener(v -> listener.onSongClick(songIds.get(position)));
    }

    @Override
    public int getItemCount() {
        return songTitles.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textView;

        ViewHolder(View v) {
            super(v);
            textView = v.findViewById(android.R.id.text1);
        }
    }
}