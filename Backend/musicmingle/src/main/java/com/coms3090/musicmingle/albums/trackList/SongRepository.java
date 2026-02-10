package com.coms3090.musicmingle.albums.trackList;

import com.coms3090.musicmingle.albums.AlbumInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SongRepository extends JpaRepository<Song, Long> {
    List<Song> findByAlbumId(Long albumId);

    List<Song> findByAlbum_Genre(String genre);
}
