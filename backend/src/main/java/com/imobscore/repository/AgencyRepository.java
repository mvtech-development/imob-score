package com.imobscore.repository;

import com.imobscore.entity.Agency;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AgencyRepository extends JpaRepository<Agency, Long> {
    Optional<Agency> findBySlug(String slug);
}
