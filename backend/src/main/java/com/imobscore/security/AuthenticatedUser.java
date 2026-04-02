package com.imobscore.security;

public record AuthenticatedUser(
        Long brokerId,
        Long agencyId,
        String accountType,
        boolean apiKeyClient
) {
}
