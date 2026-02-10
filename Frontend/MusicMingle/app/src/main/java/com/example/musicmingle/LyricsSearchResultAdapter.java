package com.example.musicmingle;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

// adapter for displaying song search results
public class LyricsSearchResultAdapter extends RecyclerView.Adapter<LyricsSearchResultAdapter.ViewHolder> {

    // data lists for song results
    private ArrayList<String> songTitles;
    private ArrayList<String> artistNames;
    private ArrayList<String> songUrls;

    // listener for when user clicks on a result
    private OnItemClickListener listener;


    // interface for click handling
    public interface OnItemClickListener {
        void onItemClick(String url); // opens song URL in browser
    }

    /**
     * adapter constructor
     *
     * @param songTitles - list of song titles
     * @param artistNames - list of artist names
     * @param songUrls - list of Genius URLs for each song
     * @param listener - callback to handle click on each item
     */
    public LyricsSearchResultAdapter(ArrayList<String> songTitles, ArrayList<String> artistNames, ArrayList<String> songUrls, OnItemClickListener listener) {
        this.songTitles = songTitles;
        this.artistNames = artistNames;
        this.songUrls = songUrls;
        this.listener = listener;
    }

    // called when RecyclerView needs a new ViewHolder
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // built in android layout with two TextViews (text1, text2)
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);
        return new ViewHolder(view);
    }

    // binds data to views in each row
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String title = songTitles.get(position);
        String artist = artistNames.get(position);
        String url = songUrls.get(position);

        // sets text content for title & artist
        holder.titleTextView.setText(title);
        holder.artistTextView.setText("By " + artist);

        // sets click listener to open song URL
        holder.itemView.setOnClickListener(v -> listener.onItemClick(url));
    }

    @Override
    public int getItemCount() {
        return songTitles.size(); // returns the total number of results
    }

    // ViewHolder class for individual result items
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView titleTextView;
        TextView artistTextView;

        ViewHolder(View itemView) {
            super(itemView);
            // simple_list_item_2 -> text1 = title & text2 = artist
            titleTextView = itemView.findViewById(android.R.id.text1);
            artistTextView = itemView.findViewById(android.R.id.text2);
        }
    }
}