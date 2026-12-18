package com.teknotama.crm.model;

/**
 * Hasil keluaran Fitur AI #1 (AI Follow-Up Assistant, SRS.TCRM.01-020) yang mengikuti prinsip
 * Human-in-the-Loop (BR-06): menghasilkan ringkasan handover 2 kalimat serta draf pesan siap salin.
 */
public record FollowupSuggestion(
        String executiveSummary,
        String whatsappDraft,
        String emailDraft,
        boolean aiGenerated,
        String statusMessage
) {
}
