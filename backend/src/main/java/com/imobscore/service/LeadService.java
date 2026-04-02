package com.imobscore.service;

import com.imobscore.dto.LeadCreateRequest;
import com.imobscore.entity.*;
import com.imobscore.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

@Service
public class LeadService {

    private final AgencyRepository agencyRepository;
    private final BrokerRepository brokerRepository;
    private final LeadRepository leadRepository;
    private final LeadAttachmentRepository attachmentRepository;
    private final LeadScoreRepository leadScoreRepository;
    private final ScoringService scoringService;
    private final SummaryService summaryService;
    private final OpenAiVisionService openAiVisionService;

    public LeadService(AgencyRepository agencyRepository,
                       BrokerRepository brokerRepository,
                       LeadRepository leadRepository,
                       LeadAttachmentRepository attachmentRepository,
                       LeadScoreRepository leadScoreRepository,
                       ScoringService scoringService,
                       SummaryService summaryService,
                       OpenAiVisionService openAiVisionService) {
        this.agencyRepository = agencyRepository;
        this.brokerRepository = brokerRepository;
        this.leadRepository = leadRepository;
        this.attachmentRepository = attachmentRepository;
        this.leadScoreRepository = leadScoreRepository;
        this.scoringService = scoringService;
        this.summaryService = summaryService;
        this.openAiVisionService = openAiVisionService;
    }

    @Transactional
    public Lead createLead(LeadCreateRequest req) {
        Agency agency = agencyRepository.findById(req.agencyId()).orElseThrow();
        Broker broker = brokerRepository.findById(req.brokerId()).orElseThrow();

        Lead lead = new Lead();
        lead.setAgency(agency);
        lead.setBroker(broker);
        lead.setName(req.name());
        lead.setPhone(req.phone());
        lead.setPropertyType(req.propertyType());
        lead.setDesiredLocation(req.desiredLocation());
        lead.setDesiredPropertyValue(req.desiredPropertyValue());
        lead.setCapitalSource(req.capitalSource());
        lead.setAvailableOwnFunds(req.availableOwnFunds());
        lead.setGrossFamilyIncome(req.grossFamilyIncome());
        lead.setDownPayment(req.downPayment());
        lead.setPreApprovedCreditValue(req.preApprovedCreditValue());
        lead = leadRepository.save(lead);

        LeadScore score = scoringService.calculate(lead, false);
        leadScoreRepository.save(score);
        lead.setSummary(summaryService.buildSummary(lead, score));

        return leadRepository.save(lead);
    }

    @Transactional
    public LeadAttachment uploadAndProcess(Long leadId, AttachmentType type, MultipartFile file) throws IOException {
        Lead lead = leadRepository.findById(leadId).orElseThrow();

        Path uploadDir = Path.of("uploads");
        Files.createDirectories(uploadDir);
        String fileName = UUID.randomUUID() + "-" + file.getOriginalFilename();
        Path target = uploadDir.resolve(fileName);
        Files.write(target, file.getBytes());

        String prompt = type == AttachmentType.SERASA_SCREENSHOT
                ? "Extract Serasa score from this screenshot. Fields: serasaScore"
                : "Extract financing info. Fields: creditAmount, bank, installment";

        Map<String, Object> ocr = openAiVisionService.extractFromImage(file.getBytes(), prompt);

        LeadAttachment att = new LeadAttachment();
        att.setLead(lead);
        att.setType(type);
        att.setFilePath(target.toString());
        att.setOcrRawResponse(ocr.toString());

        if (type == AttachmentType.SERASA_SCREENSHOT && ocr.get("serasaScore") != null) {
            Integer serasa = parseInteger(ocr.get("serasaScore"));
            att.setExtractedSerasaScore(serasa);
            lead.setSerasaScore(serasa);
        }

        if (type == AttachmentType.FINANCING_PROOF) {
            att.setExtractedBank((String) ocr.get("bank"));
            BigDecimal credit = parseBigDecimal(ocr.get("creditAmount"));
            BigDecimal installment = parseBigDecimal(ocr.get("installment"));
            att.setExtractedCreditAmount(credit);
            att.setExtractedInstallment(installment);
            lead.setExtractedBank((String) ocr.get("bank"));
            lead.setExtractedCreditAmount(credit);
            lead.setExtractedInstallment(installment);
        }

        attachmentRepository.save(att);
        leadRepository.save(lead);

        LeadScore score = scoringService.calculate(lead, true);
        leadScoreRepository.save(score);
        lead.setSummary(summaryService.buildSummary(lead, score));
        leadRepository.save(lead);

        return att;
    }

    private Integer parseInteger(Object val) {
        try {
            return Integer.parseInt(String.valueOf(val).replaceAll("[^\\d]", ""));
        } catch (Exception e) {
            return null;
        }
    }

    private BigDecimal parseBigDecimal(Object val) {
        if (val == null) return null;
        String digits = String.valueOf(val).replaceAll("[^\\d,\\.]", "").replace(",", ".");
        if (digits.isBlank()) return null;
        try {
            return new BigDecimal(digits);
        } catch (Exception e) {
            return null;
        }
    }
}
