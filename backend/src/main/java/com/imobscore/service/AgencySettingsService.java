package com.imobscore.service;

import com.imobscore.dto.AgencySettingsRequest;
import com.imobscore.dto.AgencySettingsResponse;
import com.imobscore.entity.Agency;
import com.imobscore.repository.AgencyRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class AgencySettingsService {

    private static final BigDecimal DEFAULT_INTEREST_RATE = new BigDecimal("0.12");
    private static final int DEFAULT_SERASA_LOW_THRESHOLD = 400;

    private final AgencyRepository agencyRepository;

    public AgencySettingsService(AgencyRepository agencyRepository) {
        this.agencyRepository = agencyRepository;
    }

    public AgencySettingsResponse getSettings(Long agencyId) {
        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new EntityNotFoundException("Agency not found"));
        return toResponse(agency);
    }

    @Transactional
    public AgencySettingsResponse updateSettings(Long agencyId, AgencySettingsRequest request) {
        Agency agency = agencyRepository.findById(agencyId)
                .orElseThrow(() -> new EntityNotFoundException("Agency not found"));

        BigDecimal percent = request.financingAnnualInterestRatePercent();
        if (percent == null) {
            throw new IllegalArgumentException("Financing annual interest rate is required");
        }

        BigDecimal fraction = percent
                .divide(new BigDecimal("100"), 6, RoundingMode.HALF_UP);
        if (fraction.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Financing annual interest rate must be greater than zero");
        }

        agency.setFinancingAnnualInterestRate(fraction);
        agency.setSerasaLowScoreThreshold(request.serasaLowScoreThreshold());
        agency = agencyRepository.save(agency);

        return toResponse(agency);
    }

    private AgencySettingsResponse toResponse(Agency agency) {
        BigDecimal annualRate = agency.getFinancingAnnualInterestRate();
        Integer lowThreshold = agency.getSerasaLowScoreThreshold();

        if (annualRate == null) {
            annualRate = DEFAULT_INTEREST_RATE;
        }
        if (lowThreshold == null) {
            lowThreshold = DEFAULT_SERASA_LOW_THRESHOLD;
        }

        return new AgencySettingsResponse(
                agency.getId(),
                annualRate.multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP),
                lowThreshold
        );
    }
}
