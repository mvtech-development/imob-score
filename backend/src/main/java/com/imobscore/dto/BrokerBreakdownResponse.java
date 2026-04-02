package com.imobscore.dto;

import java.util.List;

public record BrokerBreakdownResponse(
        Long brokerId,
        String brokerName,
        String qualificationLinkSlug,
        Integer totalLeads,
        Integer highQualityLeads,
        List<LeadViewResponse> leads
) {
}
