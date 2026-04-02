package com.imobscore.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "lead_scores")
public class LeadScore {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "lead_id", unique = true)
    private Lead lead;

    private BigDecimal estimatedCapacity;
    private BigDecimal financialFitRatio;
    private Integer score;

    @Enumerated(EnumType.STRING)
    private LeadClassification classification;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Lead getLead() { return lead; }
    public void setLead(Lead lead) { this.lead = lead; }
    public BigDecimal getEstimatedCapacity() { return estimatedCapacity; }
    public void setEstimatedCapacity(BigDecimal estimatedCapacity) { this.estimatedCapacity = estimatedCapacity; }
    public BigDecimal getFinancialFitRatio() { return financialFitRatio; }
    public void setFinancialFitRatio(BigDecimal financialFitRatio) { this.financialFitRatio = financialFitRatio; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public LeadClassification getClassification() { return classification; }
    public void setClassification(LeadClassification classification) { this.classification = classification; }
}
