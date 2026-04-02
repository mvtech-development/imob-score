package com.imobscore.dto;

public record CreateBrokerResponse(
        Long brokerId,
        Long agencyId,
        String brokerName,
        String brokerEmail,
        String qualificationLinkSlug
) {
}
