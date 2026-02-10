package com.coms3090.musicmingle.lyricSearch;

public class GeniusLyricsSearchTest {
    public static void main(String[] args) {
        try {
            // Test with various lyric fragments
            GeniusLyricsSearch.searchLyrics("dancing in the moonlight");
            GeniusLyricsSearch.searchLyrics("hello from the other side");
            GeniusLyricsSearch.searchLyrics("another brick in the wall");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}