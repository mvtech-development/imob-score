package com.imobscore.service;

import com.imobscore.dto.*;
import com.imobscore.entity.Broker;
import com.imobscore.entity.Lead;
import com.imobscore.entity.LeadAttachment;
import com.imobscore.entity.LeadClassification;
import com.imobscore.entity.LeadScore;
import com.imobscore.entity.QualificationLink;
import com.imobscore.repository.BrokerRepository;
import com.imobscore.repository.LeadAttachmentRepository;
import com.imobscore.repository.LeadRepository;
import com.imobscore.repository.LeadScoreRepository;
import com.imobscore.repository.QualificationLinkRepository;
import org.springframework.stereotype.Service;

import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final LeadRepository leadRepository;
    private final LeadAttachmentRepository leadAttachmentRepository;
    private final LeadScoreRepository leadScoreRepository;
    private final BrokerRepository brokerRepository;
    private final QualificationLinkRepository qualificationLinkRepository;

    public DashboardService(LeadRepository leadRepository,
                            LeadAttachmentRepository leadAttachmentRepository,
                            LeadScoreRepository leadScoreRepository,
                            BrokerRepository brokerRepository,
                            QualificationLinkRepository qualificationLinkRepository) {
        this.leadRepository = leadRepository;
        this.leadAttachmentRepository = leadAttachmentRepository;
        this.leadScoreRepository = leadScoreRepository;
        this.brokerRepository = brokerRepository;
        this.qualificationLinkRepository = qualificationLinkRepository;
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
        return new AgencyDashboardResponse(agencyId, leads.size(), high, completion, leads, byBroker(agencyId, agencyLeads));
    }

    public List<LeadViewResponse> brokerLeads(Long brokerId) {
        return toViews(leadRepository.findByBrokerIdOrderByCreatedAtDesc(brokerId));
    }

    public List<LeadViewResponse> agencyLeads(Long agencyId) {
        return toViews(leadRepository.findByAgencyIdOrderByCreatedAtDesc(agencyId));
    }

    private List<LeadViewResponse> toViews(List<Lead> leads) {
        Map<Long, List<LeadAttachmentViewResponse>> attachmentsByLead = mapAttachments(leads);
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
                    lead.getSerasaScore(),
                    s,
                    classification,
                    lead.getSummary(),
                    attachmentsByLead.getOrDefault(lead.getId(), List.of())
            );
        }).sorted(Comparator.comparingInt(LeadViewResponse::score).reversed()).toList();
    }

    private Map<Long, List<LeadAttachmentViewResponse>> mapAttachments(List<Lead> leads) {
        if (leads.isEmpty()) {
            return Map.of();
        }
        List<Long> leadIds = leads.stream().map(Lead::getId).toList();
        return leadAttachmentRepository.findByLeadIdIn(leadIds).stream()
                .collect(Collectors.groupingBy(
                        att -> att.getLead().getId(),
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> list.stream()
                                        .sorted(Comparator.comparing(LeadAttachment::getCreatedAt).reversed())
                                        .map(this::toAttachmentView)
                                        .toList()
                        )
                ));
    }

    private LeadAttachmentViewResponse toAttachmentView(LeadAttachment attachment) {
        return new LeadAttachmentViewResponse(
                attachment.getId(),
                attachment.getType().name(),
                attachment.getFileName(),
                attachment.getContentType(),
                attachment.getExtractedSerasaScore(),
                attachment.getExtractedBank(),
                attachment.getExtractedConsortium(),
                attachment.getExtractedCreditAmount() != null ? attachment.getExtractedCreditAmount().toPlainString() : null,
                attachment.getExtractedInstallment() != null ? attachment.getExtractedInstallment().toPlainString() : null,
                attachment.getFileData() != null ? Base64.getEncoder().encodeToString(attachment.getFileData()) : null
        );
    }

    private List<BrokerBreakdownResponse> byBroker(Long agencyId, List<Lead> agencyLeads) {
        Map<Long, List<Lead>> groupedLeads = agencyLeads.stream()
                .collect(Collectors.groupingBy(l -> l.getBroker().getId()));

        Map<Long, String> linksByBroker = qualificationLinkRepository.findByAgencyIdAndActiveTrue(agencyId).stream()
                .collect(Collectors.toMap(q -> q.getBroker().getId(), QualificationLink::getSlug, (left, right) -> left));

        List<Broker> brokers = brokerRepository.findByAgencyIdOrderByNameAsc(agencyId);

        return brokers.stream().map(broker -> {
            List<LeadViewResponse> brokerLeads = toViews(groupedLeads.getOrDefault(broker.getId(), List.of()));
            int high = (int) brokerLeads.stream().filter(l -> "HIGH".equals(l.classification())).count();
            return new BrokerBreakdownResponse(
                    broker.getId(),
                    broker.getName(),
                    linksByBroker.get(broker.getId()),
                    brokerLeads.size(),
                    high,
                    brokerLeads
            );
        }).toList();
    }
}
