package com.imobscore.repository;

import com.imobscore.entity.QualificationLink;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface QualificationLinkRepository extends JpaRepository<QualificationLink, Long> {
    Optional<QualificationLink> findBySlugAndActiveTrue(String slug);
}
