package com.imobscore.dto;

import java.util.List;

public record LeadViewResponse(
        Long leadId,
        String leadName,
        String phone,
        String brokerName,
        String desiredPropertyValue,
        String estimatedCapacity,
        Integer serasaScore,
        Integer score,
        String classification,
        String summary,
        List<LeadAttachmentViewResponse> attachments
) {
}
