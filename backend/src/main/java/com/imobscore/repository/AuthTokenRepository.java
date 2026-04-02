package com.imobscore.repository;

import com.imobscore.entity.AuthToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthTokenRepository extends JpaRepository<AuthToken, String> {
    void deleteByBrokerId(Long brokerId);
}
