package com.imobscore.dto;

import java.math.BigDecimal;

public record AgencySettingsResponse(
        Long agencyId,
        BigDecimal financingAnnualInterestRatePercent,
        Integer serasaLowScoreThreshold
) {
}
