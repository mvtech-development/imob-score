package com.imobscore.service;

import com.imobscore.entity.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class ScoringService {

    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private static final BigDecimal ONE = BigDecimal.ONE;
    private static final BigDecimal MIN_HIGH_RATIO = new BigDecimal("0.8");
    private static final BigDecimal MIN_MEDIUM_RATIO = new BigDecimal("0.5");
    private static final BigDecimal MIN_CONSORTIUM_COVERAGE_RATIO = new BigDecimal("0.5");
    private static final BigDecimal MAX_INCOME_COMMITMENT_RATIO = new BigDecimal("0.30");
    private static final BigDecimal DEFAULT_ANNUAL_INTEREST_RATE = new BigDecimal("0.12");
    private static final int DEFAULT_SERASA_LOW_THRESHOLD = 400;
    private static final int FINANCING_TERM_MONTHS = 420;

    public LeadScore calculate(Lead lead, boolean hasUploads) {
        CapitalSource capitalSource = lead.getCapitalSource();
        boolean financingFlow = isFinancingFlow(capitalSource);
        boolean preApprovedFlow = isPreApprovedFlow(capitalSource);

        BigDecimal annualInterestRate = resolveAnnualInterestRate(lead);
        int serasaLowThreshold = resolveSerasaLowThreshold(lead);

        BigDecimal desiredValue = nz(lead.getDesiredPropertyValue());
        BigDecimal downPayment = nz(lead.getDownPayment());
        BigDecimal ownFunds = nz(lead.getAvailableOwnFunds());
        BigDecimal grossIncome = nz(lead.getGrossFamilyIncome());
        BigDecimal declaredCredit = nz(lead.getPreApprovedCreditValue());
        BigDecimal extractedCredit = lead.getExtractedCreditAmount();
        BigDecimal credit = extractedCredit != null ? extractedCredit : declaredCredit;
        BigDecimal letterContribution = preApprovedFlow ? credit : ZERO;

        BigDecimal upfrontContribution;
        if (capitalSource == CapitalSource.OWN_FUNDS) {
            upfrontContribution = ownFunds;
        } else {
            upfrontContribution = downPayment;
        }

        BigDecimal baseContribution = upfrontContribution.add(letterContribution);
        BigDecimal requiredFinancing = desiredValue.subtract(baseContribution);
        if (requiredFinancing.compareTo(ZERO) < 0) {
            requiredFinancing = ZERO;
        }

        if (capitalSource == CapitalSource.OWN_FUNDS) {
            BigDecimal capacity = desiredValue.compareTo(ZERO) > 0 ? desiredValue : ownFunds;
            BigDecimal ratio = desiredValue.compareTo(ZERO) > 0 ? ONE : ZERO;

            LeadScore leadScore = new LeadScore();
            leadScore.setLead(lead);
            leadScore.setEstimatedCapacity(capacity);
            leadScore.setFinancialFitRatio(ratio);
            leadScore.setClassification(LeadClassification.HIGH);
            leadScore.setScore(100);
            return leadScore;
        }

        BigDecimal maxInstallmentAllowed = grossIncome.multiply(MAX_INCOME_COMMITMENT_RATIO).setScale(2, RoundingMode.HALF_UP);
        BigDecimal requiredInstallment = financingFlow ? calculateMonthlyInstallment(requiredFinancing, annualInterestRate) : ZERO;
        BigDecimal maxFinancedPrincipal = financingFlow ? calculateMaxFinancedPrincipal(maxInstallmentAllowed, annualInterestRate) : ZERO;
        boolean hasIncomeForFinancing = grossIncome.compareTo(ZERO) > 0;
        boolean financingAffordable = !financingFlow
                || requiredFinancing.compareTo(ZERO) <= 0
                || (hasIncomeForFinancing && requiredInstallment.compareTo(maxInstallmentAllowed) <= 0);

        BigDecimal financedCoverage = ZERO;
        if (financingFlow && requiredFinancing.compareTo(ZERO) > 0 && hasIncomeForFinancing) {
            financedCoverage = min(requiredFinancing, maxFinancedPrincipal);
        }

        BigDecimal capacity;
        if (capitalSource == CapitalSource.PRE_APPROVED_CREDIT) {
            // Carta pode ser complementada com recursos próprios, sem entrar no fluxo de financiamento.
            capacity = credit.add(ownFunds);
        } else if (capitalSource == CapitalSource.PRE_APPROVED_CREDIT_PLUS_FINANCING) {
            capacity = baseContribution.add(financedCoverage);
        } else if (capitalSource == CapitalSource.FINANCING) {
            capacity = downPayment.add(financedCoverage);
        } else {
            capacity = credit;
        }

        BigDecimal ratio = ZERO;
        if (desiredValue.compareTo(ZERO) > 0) {
            ratio = capacity.divide(desiredValue, 4, RoundingMode.HALF_UP);
        }

        int score = 58;
        LeadClassification classification = LeadClassification.LOW;
        boolean hasSerasaScore = lead.getSerasaScore() != null;
        int serasaScore = hasSerasaScore ? lead.getSerasaScore() : 0;

        boolean highCreditAndScore = credit.compareTo(new BigDecimal("300000")) >= 0
                && lead.getSerasaScore() != null
                && lead.getSerasaScore() >= 700;
        boolean meaningfulCoverage = desiredValue.compareTo(BigDecimal.ZERO) <= 0
                || (lead.getExtractedCreditAmount() != null
                && lead.getExtractedCreditAmount().divide(desiredValue, 4, RoundingMode.HALF_UP).compareTo(MIN_CONSORTIUM_COVERAGE_RATIO) >= 0);
        boolean verifiedConsortiumLetter = preApprovedFlow
                && lead.getExtractedCreditAmount() != null
                && lead.getExtractedCreditAmount().compareTo(new BigDecimal("50000")) >= 0
                && lead.getExtractedConsortium() != null
                && !lead.getExtractedConsortium().isBlank()
                && meaningfulCoverage;

        boolean incomeCommitted = financingFlow
                && requiredFinancing.compareTo(ZERO) > 0
                && (!hasIncomeForFinancing || !financingAffordable);

        if (incomeCommitted) {
            classification = LeadClassification.LOW;
            score = 36;
        } else if (ratio.compareTo(MIN_HIGH_RATIO) >= 0 || verifiedConsortiumLetter || highCreditAndScore) {
            classification = LeadClassification.HIGH;
            score = verifiedConsortiumLetter ? 90 : 85;
        } else if (ratio.compareTo(MIN_MEDIUM_RATIO) >= 0) {
            classification = LeadClassification.MEDIUM;
            score = 65;
        } else {
            classification = LeadClassification.LOW;
            score = 50;
        }

        if (financingFlow && !incomeCommitted && requiredFinancing.compareTo(ZERO) > 0) {
            score += 6;
        }

        if (verifiedConsortiumLetter) {
            score += 4;
        }

        if (hasSerasaScore) {
            if (serasaScore < serasaLowThreshold) {
                classification = LeadClassification.LOW;
                score = Math.min(score, 32);
            } else {
                if (serasaScore >= 760 && ratio.compareTo(MIN_MEDIUM_RATIO) >= 0 && !incomeCommitted) {
                    classification = LeadClassification.HIGH;
                    score = Math.max(score, 82);
                }
            }
        }

        if (hasSerasaScore) {
            if (serasaScore >= 700) score += 8;
            else if (serasaScore >= 550) score += 4;
            else if (serasaScore < serasaLowThreshold) score -= 8;
        }

        if (hasUploads) {
            score += 5;
        }

        score = Math.max(score, 0);
        score = Math.min(score, 99);

        LeadScore leadScore = new LeadScore();
        leadScore.setLead(lead);
        leadScore.setEstimatedCapacity(capacity);
        leadScore.setFinancialFitRatio(ratio);
        leadScore.setClassification(classification);
        leadScore.setScore(score);
        return leadScore;
    }

    private boolean isPreApprovedFlow(CapitalSource capitalSource) {
        return capitalSource == CapitalSource.PRE_APPROVED_CREDIT
                || capitalSource == CapitalSource.PRE_APPROVED_CREDIT_PLUS_FINANCING;
    }

    private boolean isFinancingFlow(CapitalSource capitalSource) {
        return capitalSource == CapitalSource.FINANCING
                || capitalSource == CapitalSource.PRE_APPROVED_CREDIT_PLUS_FINANCING;
    }

    private BigDecimal calculateMonthlyInstallment(BigDecimal principal, BigDecimal annualInterestRate) {
        if (principal == null || principal.compareTo(ZERO) <= 0) {
            return ZERO;
        }

        BigDecimal monthlyRate = annualInterestRate.divide(new BigDecimal("12"), 10, RoundingMode.HALF_UP);
        if (monthlyRate.compareTo(ZERO) == 0) {
            return principal.divide(new BigDecimal(FINANCING_TERM_MONTHS), 2, RoundingMode.HALF_UP);
        }

        double rate = monthlyRate.doubleValue();
        double factor = Math.pow(1 + rate, FINANCING_TERM_MONTHS);
        double installment = principal.doubleValue() * rate * factor / (factor - 1);
        return BigDecimal.valueOf(installment).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateMaxFinancedPrincipal(BigDecimal maxInstallment, BigDecimal annualInterestRate) {
        if (maxInstallment == null || maxInstallment.compareTo(ZERO) <= 0) {
            return ZERO;
        }

        BigDecimal monthlyRate = annualInterestRate.divide(new BigDecimal("12"), 10, RoundingMode.HALF_UP);
        if (monthlyRate.compareTo(ZERO) == 0) {
            return maxInstallment.multiply(new BigDecimal(FINANCING_TERM_MONTHS)).setScale(2, RoundingMode.HALF_UP);
        }

        double rate = monthlyRate.doubleValue();
        double factor = (1 - Math.pow(1 + rate, -FINANCING_TERM_MONTHS)) / rate;
        double principal = maxInstallment.doubleValue() * factor;
        return BigDecimal.valueOf(principal).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal nz(BigDecimal value) {
        return value != null ? value : ZERO;
    }

    private BigDecimal min(BigDecimal left, BigDecimal right) {
        return left.compareTo(right) <= 0 ? left : right;
    }

    private BigDecimal resolveAnnualInterestRate(Lead lead) {
        if (lead.getAgency() != null && lead.getAgency().getFinancingAnnualInterestRate() != null) {
            BigDecimal configured = lead.getAgency().getFinancingAnnualInterestRate();
            if (configured.compareTo(ZERO) > 0) {
                return configured;
            }
        }
        return DEFAULT_ANNUAL_INTEREST_RATE;
    }

    private int resolveSerasaLowThreshold(Lead lead) {
        if (lead.getAgency() != null && lead.getAgency().getSerasaLowScoreThreshold() != null) {
            return lead.getAgency().getSerasaLowScoreThreshold();
        }
        return DEFAULT_SERASA_LOW_THRESHOLD;
    }
}
