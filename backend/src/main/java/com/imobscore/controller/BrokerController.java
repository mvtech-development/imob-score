package com.imobscore.controller;

import com.imobscore.dto.CreateBrokerRequest;
import com.imobscore.dto.CreateBrokerResponse;
import com.imobscore.security.AuthenticatedUser;
import com.imobscore.service.AccessGuard;
import com.imobscore.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/brokers")
public class BrokerController {

    private final AccessGuard accessGuard;
    private final AuthService authService;

    public BrokerController(AccessGuard accessGuard, AuthService authService) {
        this.accessGuard = accessGuard;
        this.authService = authService;
    }

    @PostMapping
    public CreateBrokerResponse createBroker(@Valid @RequestBody CreateBrokerRequest request) {
        AuthenticatedUser user = accessGuard.requireAuthenticatedUser();
        if (user.apiKeyClient()) {
            throw new IllegalArgumentException("API key client cannot create brokers through onboarding endpoint");
        }
        if (!"AGENCY".equalsIgnoreCase(user.accountType())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only agency accounts can create new brokers");
        }
        return authService.createBroker(user.agencyId(), request);
    }
}
