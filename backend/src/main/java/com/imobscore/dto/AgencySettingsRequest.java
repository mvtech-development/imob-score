package com.imobscore.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AgencySettingsRequest(
        @NotNull @Min(1) @Max(100) BigDecimal financingAnnualInterestRatePercent,
        @NotNull @Min(0) @Max(1000) Integer serasaLowScoreThreshold
) {
}
