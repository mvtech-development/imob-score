package com.imobscore.dto;

public record LeadUploadResponse(
        Long attachmentId,
        String type,
        Integer extractedSerasaScore,
        String extractedBank,
        String extractedConsortium,
        String extractedCreditAmount,
        String extractedInstallment,
        Boolean ocrValidated
) {
}
