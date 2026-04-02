package com.imobscore.service;

import com.imobscore.dto.*;
import com.imobscore.entity.Lead;
import com.imobscore.entity.LeadClassification;
import com.imobscore.entity.LeadScore;
import com.imobscore.repository.LeadRepository;
import com.imobscore.repository.LeadScoreRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class DashboardService {

    private final LeadRepository leadRepository;
    private final LeadScoreRepository leadScoreRepository;

    public DashboardService(LeadRepository leadRepository, LeadScoreRepository leadScoreRepository) {
        this.leadRepository = leadRepository;
        this.leadScoreRepository = leadScoreRepository;
    }

    public BrokerDashboardResponse brokerDashboard(Long brokerId) {
        List<LeadViewResponse> leads = toViews(leadRepository.findByBrokerIdOrderByCreatedAtDesc(brokerId));
        int high = (int) leads.stream().filter(l -> "HIGH".equals(l.classification())).count();
        return new BrokerDashboardResponse(brokerId, leads.size(), high, leads);
    }

    public AgencyDashboardResponse agencyDashboard(Long agencyId) {
        List<Lead> agencyLeads = leadRepository.findByAgencyIdOrderByCreatedAtDesc(agencyId);
        List<LeadViewResponse> leads = toViews(agencyLeads);
        int high = (int) leads.stream().filter(l -> "HIGH".equals(l.classification())).count();
        double completion = agencyLeads.isEmpty() ? 0d : agencyLeads.stream().filter(Lead::isCompleted).count() * 100d / agencyLeads.size();
        return new AgencyDashboardResponse(agencyId, leads.size(), high, completion, leads);
    }

    public List<LeadViewResponse> brokerLeads(Long brokerId) {
        return toViews(leadRepository.findByBrokerIdOrderByCreatedAtDesc(brokerId));
    }

    public List<LeadViewResponse> agencyLeads(Long agencyId) {
        return toViews(leadRepository.findByAgencyIdOrderByCreatedAtDesc(agencyId));
    }

    private List<LeadViewResponse> toViews(List<Lead> leads) {
        return leads.stream().map(lead -> {
            LeadScore score = leadScoreRepository.findByLeadId(lead.getId()).orElse(null);
            int s = score != null ? score.getScore() : 0;
            String classification = score != null ? score.getClassification().name() : LeadClassification.LOW.name();
            String capacity = score != null && score.getEstimatedCapacity() != null ? score.getEstimatedCapacity().toPlainString() : "0";
            return new LeadViewResponse(
                    lead.getId(),
                    lead.getName(),
                    lead.getPhone(),
                    lead.getBroker().getName(),
                    lead.getDesiredPropertyValue() != null ? lead.getDesiredPropertyValue().toPlainString() : "0",
                    capacity,
                    s,
                    classification,
                    lead.getSummary()
            );
        }).sorted(Comparator.comparingInt(LeadViewResponse::score).reversed()).toList();
    }
}
