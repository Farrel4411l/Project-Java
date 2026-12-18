package com.teknotama.crm.model;

import java.util.List;

/**
 * Hasil keluaran Fitur AI #2 (AI Blocker &amp; Closing Insight, SRS.TCRM.01-023) yang mengelompokkan
 * alasan kendala secara semantik dan merumuskan rekomendasi aksi tanpa mengubah metrik angka deterministik (BR-05).
 */
public record BlockerInsight(
        List<BlockerCluster> clusters,
        List<String> recommendations,
        boolean aiGenerated,
        String statusMessage
) {
    public record BlockerCluster(String category, int count, String percentage, String summary) {
    }
}
