package com.coms3090.musicmingle.recommendations;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {
    public boolean existsByUserUsername(String username);

    public Recommendation findByUserUsername(String username);

    public void deleteByUserUsername(String username);
}
