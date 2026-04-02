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

    private String fileName;

    private String contentType;

    @Column(name = "file_data", columnDefinition = "bytea")
    private byte[] fileData;

    @Column(length = 2000)
    private String ocrRawResponse;

    private Integer extractedSerasaScore;
    private String extractedBank;
    private String extractedConsortium;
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
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
    public byte[] getFileData() { return fileData; }
    public void setFileData(byte[] fileData) { this.fileData = fileData; }
    public String getOcrRawResponse() { return ocrRawResponse; }
    public void setOcrRawResponse(String ocrRawResponse) { this.ocrRawResponse = ocrRawResponse; }
    public Integer getExtractedSerasaScore() { return extractedSerasaScore; }
    public void setExtractedSerasaScore(Integer extractedSerasaScore) { this.extractedSerasaScore = extractedSerasaScore; }
    public String getExtractedBank() { return extractedBank; }
    public void setExtractedBank(String extractedBank) { this.extractedBank = extractedBank; }
    public String getExtractedConsortium() { return extractedConsortium; }
    public void setExtractedConsortium(String extractedConsortium) { this.extractedConsortium = extractedConsortium; }
    public java.math.BigDecimal getExtractedCreditAmount() { return extractedCreditAmount; }
    public void setExtractedCreditAmount(java.math.BigDecimal extractedCreditAmount) { this.extractedCreditAmount = extractedCreditAmount; }
    public java.math.BigDecimal getExtractedInstallment() { return extractedInstallment; }
    public void setExtractedInstallment(java.math.BigDecimal extractedInstallment) { this.extractedInstallment = extractedInstallment; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
