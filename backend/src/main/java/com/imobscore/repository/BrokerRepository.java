package com.imobscore.repository;

import com.imobscore.entity.Broker;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface BrokerRepository extends JpaRepository<Broker, Long> {
    Optional<Broker> findBySlug(String slug);
    Optional<Broker> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByCpf(String cpf);
    List<Broker> findByAgencyIdOrderByNameAsc(Long agencyId);
}
