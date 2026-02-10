package com.coms3090.musicmingle.albums;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AlbumRepository extends JpaRepository<AlbumInfo, Long> {
    Optional<AlbumInfo> findByTitleAndArtistAndReleaseYear(String title, String artist, Integer releaseYear);

    List<AlbumInfo> findByGenre(String genre);

    List<AlbumInfo> findByArtist(String artist);

    List<AlbumInfo> findByReleaseYear(int releaseYear);

    List<AlbumInfo> findByTitle(String title);

}