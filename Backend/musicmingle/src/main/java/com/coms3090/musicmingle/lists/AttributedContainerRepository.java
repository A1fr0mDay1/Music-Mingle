package com.coms3090.musicmingle.lists;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AttributedContainerRepository extends JpaRepository<AttributedContainer, Long> {
    public void deleteByAttributionId(Long id);
    public AttributedContainer findByAttributionId(Long id);
}
