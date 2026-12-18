package com.teknotama.crm.model;

/**
 * <h2>Enumerasi 4 Status Administratif Dokumentasi Penagihan ({@code doc_status})</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 3 — Domain Model / Static Enum ({@code com.teknotama.crm.model}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-006} (kelengkapan bukti pekerjaan syarat invoicing), {@code UR.TCRM.01-009}, {@code OBS.01-002}.</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-015} (4 status administratif), {@code SRS.TCRM.01-023} (proyek Won menunggu dokumentasi).</li>
 *     <li><b>Traceability SDD:</b> Section 4.2, Section 5.2.3.1, Section 6.1.2 (terintegrasi Two-Tier Photo Storage pada {@code lead_attachments}).</li>
 *     <li><b>Sintaks &amp; Konsep Java Kunci:</b>
 *         Enum dengan normalisasi kompatibilitas mundur di dalam {@code fromLabel()} agar label versi lama
 *         tetap dapat dibaca aman tanpa melempar exception.</li>
 * </ul>
 */
public enum DocBillingStatus {
    BELUM_ADA("Belum Ada Pekerjaan Lapangan"),
    MENUNGGU_DOK("Menunggu Dokumentasi"),
    SIAP_TAGIH("Dokumentasi Lengkap / Siap Tagih"),
    SUDAH_DITAGIH("Sudah Ditagih / Lunas");

    private final String label;

    DocBillingStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** Memetakan nilai string dari kolom {@code doc_status} menjadi konstanta enum, termasuk kompatibilitas label v1. */
    public static DocBillingStatus fromLabel(String label) {
        if (label == null || label.isBlank()) {
            return BELUM_ADA;
        }
        String normalized = label.trim();
        for (DocBillingStatus value : values()) {
            if (value.label.equalsIgnoreCase(normalized) || value.name().equalsIgnoreCase(normalized)) {
                return value;
            }
        }
        // Kompatibilitas label versi sebelumnya agar data historis tetap aman terbaca.
        if ("Menunggu Dokumentasi Lapangan".equalsIgnoreCase(normalized)) {
            return MENUNGGU_DOK;
        }
        if ("Dokumentasi Lengkap - Siap Tagih".equalsIgnoreCase(normalized)) {
            return SIAP_TAGIH;
        }
        return BELUM_ADA;
    }

    @Override
    public String toString() {
        return label;
    }
}
