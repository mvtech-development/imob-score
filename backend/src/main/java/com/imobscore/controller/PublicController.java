package com.imobscore.controller;

import com.imobscore.dto.LeadCreateRequest;
import com.imobscore.dto.LeadUploadResponse;
import com.imobscore.dto.QualificationLinkResponse;
import com.imobscore.entity.AttachmentType;
import com.imobscore.entity.Lead;
import com.imobscore.entity.LeadAttachment;
import com.imobscore.entity.QualificationLink;
import com.imobscore.repository.QualificationLinkRepository;
import com.imobscore.service.LeadService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.EntityNotFoundException;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/public")
public class PublicController {

    private final QualificationLinkRepository linkRepository;
    private final LeadService leadService;

    public PublicController(QualificationLinkRepository linkRepository, LeadService leadService) {
        this.linkRepository = linkRepository;
        this.leadService = leadService;
    }

    @GetMapping("/q/{linkSlug}")
    public QualificationLinkResponse getLink(@PathVariable String linkSlug) {
        QualificationLink link = linkRepository.findBySlugAndActiveTrue(linkSlug).orElseThrow(() -> new EntityNotFoundException("Qualification link not found"));
        return new QualificationLinkResponse(
                link.getAgency().getId(),
                link.getAgency().getName(),
                link.getBroker().getId(),
                link.getBroker().getName(),
                "Vamos entender seu perfil para te mostrar imóveis ideais"
        );
    }

    @PostMapping("/leads")
    public Map<String, Object> createLead(@Valid @RequestBody LeadCreateRequest request) {
        Lead lead = leadService.createLead(request);
        return Map.of("leadId", lead.getId(), "summary", lead.getSummary());
    }

    @PostMapping(value = "/leads/{id}/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public LeadUploadResponse upload(@PathVariable Long id,
                                     @RequestPart("type") String type,
                                     @RequestPart("file") MultipartFile file) throws IOException {
        LeadAttachment att = leadService.uploadAndProcess(id, AttachmentType.valueOf(type), file);
        return new LeadUploadResponse(
                att.getId(),
                att.getType().name(),
                att.getExtractedSerasaScore(),
                att.getExtractedBank(),
                att.getExtractedConsortium(),
                att.getExtractedCreditAmount() != null ? att.getExtractedCreditAmount().toPlainString() : null,
                att.getExtractedInstallment() != null ? att.getExtractedInstallment().toPlainString() : null,
                att.getExtractedCreditAmount() != null
                        && att.getExtractedConsortium() != null
                        && !att.getExtractedConsortium().isBlank()
        );
    }
}
