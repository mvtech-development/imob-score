package com.imobscore.service;

import com.imobscore.entity.Broker;
import com.imobscore.security.AuthenticatedUser;
import com.imobscore.repository.BrokerRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AccessGuard {

    private final BrokerRepository brokerRepository;

    public AccessGuard(BrokerRepository brokerRepository) {
        this.brokerRepository = brokerRepository;
    }

    public AuthenticatedUser requireAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthenticatedUser user)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }
        return user;
    }

    public void assertCanAccessAgency(Long agencyId) {
        AuthenticatedUser user = requireAuthenticatedUser();
        if (user.apiKeyClient()) {
            return;
        }
        if (!agencyId.equals(user.agencyId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have access to this agency dashboard");
        }
    }

    public void assertCanAccessBroker(Long brokerId) {
        AuthenticatedUser user = requireAuthenticatedUser();
        if (user.apiKeyClient()) {
            return;
        }

        Broker broker = brokerRepository.findById(brokerId)
                .orElseThrow(() -> new EntityNotFoundException("Broker not found"));

        if (!broker.getAgency().getId().equals(user.agencyId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have access to this broker dashboard");
        }
    }
}
