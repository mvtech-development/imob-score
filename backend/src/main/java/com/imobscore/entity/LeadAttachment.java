package com.imobscore.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "lead_attachments")
public class LeadAttachment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "lead_id")
    private Lead lead;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AttachmentType type;

    @Column(nullable = false)
    private String filePath;

    @Column(length = 2000)
    private String ocrRawResponse;

    private Integer extractedSerasaScore;
    private String extractedBank;
    private java.math.BigDecimal extractedCreditAmount;
    private java.math.BigDecimal extractedInstallment;

    private OffsetDateTime createdAt = OffsetDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Lead getLead() { return lead; }
    public void setLead(Lead lead) { this.lead = lead; }
    public AttachmentType getType() { return type; }
    public void setType(AttachmentType type) { this.type = type; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public String getOcrRawResponse() { return ocrRawResponse; }
    public void setOcrRawResponse(String ocrRawResponse) { this.ocrRawResponse = ocrRawResponse; }
    public Integer getExtractedSerasaScore() { return extractedSerasaScore; }
    public void setExtractedSerasaScore(Integer extractedSerasaScore) { this.extractedSerasaScore = extractedSerasaScore; }
    public String getExtractedBank() { return extractedBank; }
    public void setExtractedBank(String extractedBank) { this.extractedBank = extractedBank; }
    public java.math.BigDecimal getExtractedCreditAmount() { return extractedCreditAmount; }
    public void setExtractedCreditAmount(java.math.BigDecimal extractedCreditAmount) { this.extractedCreditAmount = extractedCreditAmount; }
    public java.math.BigDecimal getExtractedInstallment() { return extractedInstallment; }
    public void setExtractedInstallment(java.math.BigDecimal extractedInstallment) { this.extractedInstallment = extractedInstallment; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
