package com.imobscore.controller;

import com.imobscore.dto.AgencyDashboardResponse;
import com.imobscore.dto.BrokerDashboardResponse;
import com.imobscore.dto.LeadViewResponse;
import com.imobscore.service.AccessGuard;
import com.imobscore.service.DashboardService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class DashboardController {

    private final DashboardService dashboardService;
    private final AccessGuard accessGuard;

    public DashboardController(DashboardService dashboardService, AccessGuard accessGuard) {
        this.dashboardService = dashboardService;
        this.accessGuard = accessGuard;
    }

    @GetMapping("/brokers/{id}/leads")
    public List<LeadViewResponse> brokerLeads(@PathVariable Long id) {
        accessGuard.assertCanAccessBroker(id);
        return dashboardService.brokerLeads(id);
    }

    @GetMapping("/agencies/{id}/leads")
    public List<LeadViewResponse> agencyLeads(@PathVariable Long id) {
        accessGuard.assertCanAccessAgency(id);
        return dashboardService.agencyLeads(id);
    }

    @GetMapping("/dashboard/broker/{id}")
    public BrokerDashboardResponse brokerDashboard(@PathVariable Long id) {
        accessGuard.assertCanAccessBroker(id);
        return dashboardService.brokerDashboard(id);
    }

    @GetMapping("/dashboard/agency/{id}")
    public AgencyDashboardResponse agencyDashboard(@PathVariable Long id) {
        accessGuard.assertCanAccessAgency(id);
        return dashboardService.agencyDashboard(id);
    }
}
