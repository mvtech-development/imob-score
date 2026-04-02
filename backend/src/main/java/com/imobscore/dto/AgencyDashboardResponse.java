package com.imobscore.dto;

import java.util.List;

public record AgencyDashboardResponse(
        Long agencyId,
        Integer totalLeads,
        Integer highQualityLeads,
        Double completionRate,
        List<LeadViewResponse> leads,
        List<BrokerBreakdownResponse> brokers
) {
}
