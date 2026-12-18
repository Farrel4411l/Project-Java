package com.teknotama.crm.model;

/**
 * <h2>DTO Keluaran Fitur AI #1 — AI Follow-Up Assistant</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 3 — Transient DTO ({@code com.teknotama.crm.model}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-008}, {@code NFR.TCRM.01-003} (Graceful Degradation).</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-021}, {@code BR-06} (Human-in-the-Loop AI), {@code UC-07}.</li>
 *     <li><b>Traceability SDD:</b> Section 5.2.2.4 ({@code GeminiAiService}), Section 6.2 (Transient Data).</li>
 *     <li><b>Sintaks &amp; Konsep Java Kunci:</b>
 *         {@code public record} (fitur Java 17) yang secara otomatis men-generate konstruktor kanonis,
 *         accessor ({@code executiveSummary()}, {@code whatsappDraft()}, {@code emailDraft()}, {@code aiGenerated()}, {@code statusMessage()}),
 *         {@code equals()}, {@code hashCode()}, dan {@code toString()} dengan sifat immutable (tidak bisa diubah setelah dibuat).</li>
 * </ul>
 */
public record FollowupSuggestion(
        String executiveSummary,
        String whatsappDraft,
        String emailDraft,
        boolean aiGenerated,
        String statusMessage
) {
}
