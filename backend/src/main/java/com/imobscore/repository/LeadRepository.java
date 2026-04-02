package com.imobscore.repository;

import com.imobscore.entity.Lead;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LeadRepository extends JpaRepository<Lead, Long> {
    List<Lead> findByBrokerIdOrderByCreatedAtDesc(Long brokerId);
    List<Lead> findByAgencyIdOrderByCreatedAtDesc(Long agencyId);
}
