package com.imobscore.dto;

import com.imobscore.entity.CapitalSource;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record LeadCreateRequest(
        @NotNull Long agencyId,
        @NotNull Long brokerId,
        @NotBlank String name,
        @NotBlank String phone,
        String propertyType,
        String desiredLocation,
        @NotNull BigDecimal desiredPropertyValue,
        @NotNull CapitalSource capitalSource,
        BigDecimal availableOwnFunds,
        BigDecimal grossFamilyIncome,
        BigDecimal downPayment,
        BigDecimal preApprovedCreditValue
) {
}
