package com.imobscore.repository;

import com.imobscore.entity.QualificationLink;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface QualificationLinkRepository extends JpaRepository<QualificationLink, Long> {
    Optional<QualificationLink> findBySlugAndActiveTrue(String slug);
    Optional<QualificationLink> findByBrokerIdAndActiveTrue(Long brokerId);
    boolean existsBySlug(String slug);
    List<QualificationLink> findByAgencyIdAndActiveTrue(Long agencyId);
}
