package com.imobscore.dto;

import java.util.List;

public record BrokerDashboardResponse(
        Long brokerId,
        Integer totalLeads,
        Integer highQualityLeads,
        List<LeadViewResponse> leads
) {
}
