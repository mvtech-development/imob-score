package com.imobscore.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "leads")
public class Lead {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "agency_id")
    private Agency agency;

    @ManyToOne(optional = false)
    @JoinColumn(name = "broker_id")
    private Broker broker;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String phone;

    private String cpf;

    private String propertyType;
    private String desiredLocation;
    private BigDecimal desiredPropertyValue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CapitalSource capitalSource;

    private BigDecimal availableOwnFunds;
    private BigDecimal grossFamilyIncome;
    private BigDecimal downPayment;
    private BigDecimal preApprovedCreditValue;

    private Integer serasaScore;
    private BigDecimal extractedCreditAmount;
    private String extractedBank;
    private String extractedConsortium;
    private BigDecimal extractedInstallment;

    @Column(length = 1000)
    private String summary;

    private boolean completed = true;

    @Column(nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Agency getAgency() { return agency; }
    public void setAgency(Agency agency) { this.agency = agency; }
    public Broker getBroker() { return broker; }
    public void setBroker(Broker broker) { this.broker = broker; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public String getPropertyType() { return propertyType; }
    public void setPropertyType(String propertyType) { this.propertyType = propertyType; }
    public String getDesiredLocation() { return desiredLocation; }
    public void setDesiredLocation(String desiredLocation) { this.desiredLocation = desiredLocation; }
    public BigDecimal getDesiredPropertyValue() { return desiredPropertyValue; }
    public void setDesiredPropertyValue(BigDecimal desiredPropertyValue) { this.desiredPropertyValue = desiredPropertyValue; }
    public CapitalSource getCapitalSource() { return capitalSource; }
    public void setCapitalSource(CapitalSource capitalSource) { this.capitalSource = capitalSource; }
    public BigDecimal getAvailableOwnFunds() { return availableOwnFunds; }
    public void setAvailableOwnFunds(BigDecimal availableOwnFunds) { this.availableOwnFunds = availableOwnFunds; }
    public BigDecimal getGrossFamilyIncome() { return grossFamilyIncome; }
    public void setGrossFamilyIncome(BigDecimal grossFamilyIncome) { this.grossFamilyIncome = grossFamilyIncome; }
    public BigDecimal getDownPayment() { return downPayment; }
    public void setDownPayment(BigDecimal downPayment) { this.downPayment = downPayment; }
    public BigDecimal getPreApprovedCreditValue() { return preApprovedCreditValue; }
    public void setPreApprovedCreditValue(BigDecimal preApprovedCreditValue) { this.preApprovedCreditValue = preApprovedCreditValue; }
    public Integer getSerasaScore() { return serasaScore; }
    public void setSerasaScore(Integer serasaScore) { this.serasaScore = serasaScore; }
    public BigDecimal getExtractedCreditAmount() { return extractedCreditAmount; }
    public void setExtractedCreditAmount(BigDecimal extractedCreditAmount) { this.extractedCreditAmount = extractedCreditAmount; }
    public String getExtractedBank() { return extractedBank; }
    public void setExtractedBank(String extractedBank) { this.extractedBank = extractedBank; }
    public String getExtractedConsortium() { return extractedConsortium; }
    public void setExtractedConsortium(String extractedConsortium) { this.extractedConsortium = extractedConsortium; }
    public BigDecimal getExtractedInstallment() { return extractedInstallment; }
    public void setExtractedInstallment(BigDecimal extractedInstallment) { this.extractedInstallment = extractedInstallment; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
