package com.example.musicmingle;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RecommendedAlbumAdapter extends RecyclerView.Adapter<RecommendedAlbumAdapter.ViewHolder> {

    // list of albums to display
    private List<RecommendedAlbum> albums;

    public RecommendedAlbumAdapter(List<RecommendedAlbum> albums) {
        this.albums = albums; // list of albums to display
    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // layout for one album item row
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recommendation_album, parent, false);
        return new ViewHolder(view);
    }

    // binds data from a recommended album object to view holder
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // get album at curr position
        RecommendedAlbum album = albums.get(position);

        // sets text fields with album data
        holder.titleTextView.setText(album.getTitle());
        holder.artistTextView.setText(album.getArtist());
        holder.genreTextView.setText("Genre: " + album.getGenre());
        holder.yearTextView.setText("Released: " + album.getReleaseYear());
        holder.trackCountTextView.setText("Tracks: " + album.getTrackCount());
    }

    @Override
    public int getItemCount() {
        return albums.size(); // total number of album items to display
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView titleTextView;
        TextView artistTextView;
        TextView genreTextView;
        TextView yearTextView;
        TextView trackCountTextView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            titleTextView = itemView.findViewById(R.id.albumTitle);
            artistTextView = itemView.findViewById(R.id.albumArtist);
            genreTextView = itemView.findViewById(R.id.albumGenre);
            yearTextView = itemView.findViewById(R.id.albumYear);
            trackCountTextView = itemView.findViewById(R.id.albumTrackCount);
        }
    }
}