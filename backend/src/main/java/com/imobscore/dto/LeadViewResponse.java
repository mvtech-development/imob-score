package com.imobscore.dto;

public record LeadViewResponse(
        Long leadId,
        String leadName,
        String phone,
        String brokerName,
        String desiredPropertyValue,
        String estimatedCapacity,
        Integer score,
        String classification,
        String summary
) {
}
