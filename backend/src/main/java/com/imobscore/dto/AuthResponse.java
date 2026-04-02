package com.imobscore.dto;

public record AuthResponse(
        String token,
        Long brokerId,
        String brokerName,
        String accountType,
        Long agencyId,
        String agencyName,
        String agencyCity
) {
}
