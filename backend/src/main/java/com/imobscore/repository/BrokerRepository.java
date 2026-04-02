package com.imobscore.repository;

import com.imobscore.entity.Broker;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BrokerRepository extends JpaRepository<Broker, Long> {
    Optional<Broker> findBySlug(String slug);
}
