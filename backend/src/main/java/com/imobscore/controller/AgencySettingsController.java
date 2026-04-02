package com.imobscore.controller;

import com.imobscore.dto.AgencySettingsRequest;
import com.imobscore.dto.AgencySettingsResponse;
import com.imobscore.security.AuthenticatedUser;
import com.imobscore.service.AccessGuard;
import com.imobscore.service.AgencySettingsService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/agencies")
public class AgencySettingsController {

    private final AccessGuard accessGuard;
    private final AgencySettingsService agencySettingsService;

    public AgencySettingsController(AccessGuard accessGuard, AgencySettingsService agencySettingsService) {
        this.accessGuard = accessGuard;
        this.agencySettingsService = agencySettingsService;
    }

    @GetMapping("/{id}/settings")
    public AgencySettingsResponse getSettings(@PathVariable Long id) {
        accessGuard.assertCanAccessAgency(id);
        return agencySettingsService.getSettings(id);
    }

    @PutMapping("/{id}/settings")
    public AgencySettingsResponse updateSettings(@PathVariable Long id,
                                                 @Valid @RequestBody AgencySettingsRequest request) {
        accessGuard.assertCanAccessAgency(id);

        AuthenticatedUser user = accessGuard.requireAuthenticatedUser();
        if (!user.apiKeyClient() && !"AGENCY".equalsIgnoreCase(user.accountType())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only agency accounts can update agency settings");
        }

        return agencySettingsService.updateSettings(id, request);
    }
}
