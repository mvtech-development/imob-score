package com.imobscore.repository;

import com.imobscore.entity.LeadScore;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LeadScoreRepository extends JpaRepository<LeadScore, Long> {
    Optional<LeadScore> findByLeadId(Long leadId);
}
