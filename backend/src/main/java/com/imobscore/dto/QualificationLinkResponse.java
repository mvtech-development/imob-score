package com.imobscore.dto;

public record QualificationLinkResponse(
        Long agencyId,
        String agencyName,
        Long brokerId,
        String brokerName,
        String message
) {
}
