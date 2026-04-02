package com.imobscore.controller;

import com.imobscore.dto.AuthLoginRequest;
import com.imobscore.dto.AuthResponse;
import com.imobscore.dto.AuthSignupRequest;
import com.imobscore.dto.PublicAgencyOptionResponse;
import com.imobscore.service.AuthService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/public/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/agencies")
    public List<PublicAgencyOptionResponse> listAgencies() {
        return authService.listPublicAgencies();
    }

    @PostMapping("/signup")
    public AuthResponse signup(@Valid @RequestBody AuthSignupRequest request) {
        return authService.signup(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody AuthLoginRequest request) {
        return authService.login(request);
    }
}
