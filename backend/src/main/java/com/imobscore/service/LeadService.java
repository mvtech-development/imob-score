package com.imobscore.service;

import com.imobscore.dto.LeadCreateRequest;
import com.imobscore.entity.*;
import com.imobscore.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.EntityNotFoundException;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

@Service
public class LeadService {

    private static final long MAX_UPLOAD_SIZE_BYTES = 5 * 1024 * 1024;

    private final AgencyRepository agencyRepository;
    private final BrokerRepository brokerRepository;
    private final LeadRepository leadRepository;
    private final LeadAttachmentRepository attachmentRepository;
    private final LeadScoreRepository leadScoreRepository;
    private final ScoringService scoringService;
    private final SummaryService summaryService;
    private final NativeOcrService nativeOcrService;

    public LeadService(AgencyRepository agencyRepository,
                       BrokerRepository brokerRepository,
                       LeadRepository leadRepository,
                       LeadAttachmentRepository attachmentRepository,
                       LeadScoreRepository leadScoreRepository,
                       ScoringService scoringService,
                       SummaryService summaryService,
                       NativeOcrService nativeOcrService) {
        this.agencyRepository = agencyRepository;
        this.brokerRepository = brokerRepository;
        this.leadRepository = leadRepository;
        this.attachmentRepository = attachmentRepository;
        this.leadScoreRepository = leadScoreRepository;
        this.scoringService = scoringService;
        this.summaryService = summaryService;
        this.nativeOcrService = nativeOcrService;
    }

    @Transactional
    public Lead createLead(LeadCreateRequest req) {
        Agency agency = agencyRepository.findById(req.agencyId()).orElseThrow(() -> new EntityNotFoundException("Agency not found"));
        Broker broker = brokerRepository.findById(req.brokerId()).orElseThrow(() -> new EntityNotFoundException("Broker not found"));
        if (!broker.getAgency().getId().equals(agency.getId())) {
            throw new IllegalArgumentException("Broker does not belong to this agency");
        }

        String phone = DocumentValidator.onlyDigits(req.phone());
        if (!DocumentValidator.isValidPhoneBr(phone)) {
            throw new IllegalArgumentException("Invalid phone number. Use 11 digits");
        }

        Lead lead = new Lead();
        lead.setAgency(agency);
        lead.setBroker(broker);
        lead.setName(req.name().trim());
        lead.setPhone(phone);
        lead.setPropertyType(normalizeOptionalText(req.propertyType()));
        lead.setDesiredLocation(normalizeOptionalText(req.desiredLocation()));
        lead.setDesiredPropertyValue(req.desiredPropertyValue());
        lead.setCapitalSource(req.capitalSource());
        lead.setAvailableOwnFunds(req.availableOwnFunds());
        lead.setGrossFamilyIncome(req.grossFamilyIncome());
        lead.setDownPayment(req.downPayment());
        lead.setPreApprovedCreditValue(req.preApprovedCreditValue());
        lead = leadRepository.save(lead);

        LeadScore score = saveOrUpdateLeadScore(lead, scoringService.calculate(lead, false));
        lead.setSummary(summaryService.buildSummary(lead, score));

        return leadRepository.save(lead);
    }

    @Transactional
    public LeadAttachment uploadAndProcess(Long leadId, AttachmentType type, MultipartFile file) throws IOException {
        Lead lead = leadRepository.findById(leadId).orElseThrow(() -> new EntityNotFoundException("Lead not found"));

        if (file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file is empty");
        }
        if (file.getSize() > MAX_UPLOAD_SIZE_BYTES) {
            throw new IllegalArgumentException("File exceeds max size of 5MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !(contentType.equals("image/png") || contentType.equals("image/jpeg") || contentType.equals("image/jpg"))) {
            throw new IllegalArgumentException("Only PNG or JPG images are supported");
        }

        Path uploadDir = Path.of("uploads");
        Files.createDirectories(uploadDir);
        String fileName = UUID.randomUUID() + "-" + file.getOriginalFilename();
        Path target = uploadDir.resolve(fileName);
        byte[] fileBytes = file.getBytes();
        Files.write(target, fileBytes);

        Map<String, Object> ocr = nativeOcrService.analyzeImage(fileBytes, type);

        LeadAttachment att = new LeadAttachment();
        att.setLead(lead);
        att.setType(type);
        att.setFilePath(target.toString());
        att.setFileName(file.getOriginalFilename());
        att.setContentType(contentType);
        att.setFileData(fileBytes);
        att.setOcrRawResponse(ocr.toString());

        if (type == AttachmentType.SERASA_SCREENSHOT && ocr.get("serasaScore") != null) {
            Integer serasa = parseInteger(ocr.get("serasaScore"));
            att.setExtractedSerasaScore(serasa);
            lead.setSerasaScore(serasa);
        }

        if (type == AttachmentType.FINANCING_PROOF) {
            att.setExtractedBank((String) ocr.get("bank"));
            att.setExtractedConsortium((String) ocr.get("consortium"));
            BigDecimal credit = parseBigDecimal(ocr.get("creditAmount"));
            BigDecimal installment = parseBigDecimal(ocr.get("installment"));
            att.setExtractedCreditAmount(credit);
            att.setExtractedInstallment(installment);
            lead.setExtractedBank((String) ocr.get("bank"));
            lead.setExtractedConsortium((String) ocr.get("consortium"));
            lead.setExtractedCreditAmount(credit);
            lead.setExtractedInstallment(installment);

        }

        attachmentRepository.save(att);
        leadRepository.save(lead);

        LeadScore score = saveOrUpdateLeadScore(lead, scoringService.calculate(lead, true));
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

    private String normalizeOptionalText(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private LeadScore saveOrUpdateLeadScore(Lead lead, LeadScore calculated) {
        LeadScore persisted = leadScoreRepository.findByLeadId(lead.getId())
                .orElseGet(() -> {
                    LeadScore score = new LeadScore();
                    score.setLead(lead);
                    return score;
                });

        persisted.setEstimatedCapacity(calculated.getEstimatedCapacity());
        persisted.setFinancialFitRatio(calculated.getFinancialFitRatio());
        persisted.setClassification(calculated.getClassification());
        persisted.setScore(calculated.getScore());

        return leadScoreRepository.save(persisted);
    }
}
