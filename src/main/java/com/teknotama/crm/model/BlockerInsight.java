package com.teknotama.crm.model;

import java.util.List;

/**
 * <h2>DTO Keluaran Fitur AI #2 — AI Blocker &amp; Closing Insight</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 3 — Transient DTO ({@code com.teknotama.crm.model}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-009}, {@code NFR.TCRM.01-003}.</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-023}, {@code BR-05} (metrik tetap Java, AI hanya analisis semantik), {@code BR-06}, {@code UC-07}.</li>
 *     <li><b>Traceability SDD:</b> Section 5.2.2.4 ({@code GeminiAiService}), Section 6.2 (Transient Data).</li>
 *     <li><b>Sintaks &amp; Konsep Java Kunci:</b>
 *         Nested {@code public record BlockerCluster} di dalam {@code public record BlockerInsight},
 *         memanfaatkan struktur data immutable Java 17 untuk membawa daftar klaster semantik beserta 3 rekomendasi aksi.</li>
 * </ul>
 */
public record BlockerInsight(
        List<BlockerCluster> clusters,
        List<String> recommendations,
        boolean aiGenerated,
        String statusMessage
) {
    /**
     * Merepresentasikan satu kelompok tema kendala semantik (misal: Harga/Budget, Teknis Site, Jadwal PIC)
     * beserta jumlah kasus, persentase proporsi, dan ringkasan 1 kalimat.
     */
    public record BlockerCluster(String category, int count, String percentage, String summary) {
    }
}
