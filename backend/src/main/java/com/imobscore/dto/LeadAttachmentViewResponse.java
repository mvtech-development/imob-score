package com.imobscore.dto;

public record LeadAttachmentViewResponse(
        Long attachmentId,
        String type,
        String fileName,
        String contentType,
        Integer extractedSerasaScore,
        String extractedBank,
        String extractedConsortium,
        String extractedCreditAmount,
        String extractedInstallment,
        String base64Data
) {
}
