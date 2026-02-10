package com.coms3090.musicmingle.reviews;

import com.coms3090.musicmingle.albums.AlbumInfo;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    public Review findByReviewId(long id);

    public Review findByUserUsernameAndAlbum(String user, AlbumInfo album);

    public List<Review> findByUserUsername(String user);

    public List<Review> findByAlbumTitle(String title);

    public List<Review> findByAlbumId(Long id);

    public boolean existsByAlbumId(Long id);

    public boolean existsByUserUsernameAndAlbumId(String user, Long id);

    public boolean existsByReviewId(Long id);

    public boolean existsByAlbum(AlbumInfo album);

    @Transactional
    public void deleteById(Long id);
    @Transactional
    public void deleteByUserUsernameAndAlbum(String user, AlbumInfo album);
    @Transactional
    public void deleteByUserUsernameAndAlbumId(String user, Long id);

}
