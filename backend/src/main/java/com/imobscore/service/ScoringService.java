package com.imobscore.service;

import com.imobscore.entity.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class ScoringService {

    public LeadScore calculate(Lead lead, boolean hasUploads) {
        BigDecimal credit = lead.getExtractedCreditAmount() != null ? lead.getExtractedCreditAmount()
                : lead.getPreApprovedCreditValue() != null ? lead.getPreApprovedCreditValue() : BigDecimal.ZERO;

        BigDecimal downPayment = lead.getDownPayment() != null ? lead.getDownPayment() : BigDecimal.ZERO;
        BigDecimal ownFunds = lead.getAvailableOwnFunds() != null ? lead.getAvailableOwnFunds() : BigDecimal.ZERO;

        BigDecimal capacity;
        if (lead.getCapitalSource() == CapitalSource.OWN_FUNDS) {
            capacity = ownFunds;
        } else if (lead.getCapitalSource() == CapitalSource.PRE_APPROVED_CREDIT) {
            capacity = credit;
        } else {
            capacity = downPayment.add(credit);
        }

        BigDecimal ratio = BigDecimal.ZERO;
        if (lead.getDesiredPropertyValue() != null && lead.getDesiredPropertyValue().compareTo(BigDecimal.ZERO) > 0) {
            ratio = capacity.divide(lead.getDesiredPropertyValue(), 4, RoundingMode.HALF_UP);
        }

        int score = 35;
        LeadClassification classification = LeadClassification.LOW;

        boolean strongCashBuyer = lead.getCapitalSource() == CapitalSource.OWN_FUNDS && ratio.compareTo(new BigDecimal("0.9")) >= 0;
        boolean highCreditAndScore = credit.compareTo(new BigDecimal("300000")) >= 0
                && lead.getSerasaScore() != null
                && lead.getSerasaScore() >= 700;

        if (ratio.compareTo(new BigDecimal("0.8")) >= 0 || strongCashBuyer || highCreditAndScore) {
            classification = LeadClassification.HIGH;
            score = 85;
        } else if (ratio.compareTo(new BigDecimal("0.5")) >= 0) {
            classification = LeadClassification.MEDIUM;
            score = 65;
        }

        if (lead.getSerasaScore() != null) {
            if (lead.getSerasaScore() >= 700) score += 8;
            else if (lead.getSerasaScore() >= 550) score += 4;
        }

        if (hasUploads) {
            score += 5;
        }

        score = Math.min(score, 99);

        LeadScore leadScore = new LeadScore();
        leadScore.setLead(lead);
        leadScore.setEstimatedCapacity(capacity);
        leadScore.setFinancialFitRatio(ratio);
        leadScore.setClassification(classification);
        leadScore.setScore(score);
        return leadScore;
    }
}
