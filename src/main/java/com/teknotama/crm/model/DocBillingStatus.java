package com.teknotama.crm.model;

/**
 * Status administratif kelengkapan dokumentasi pekerjaan lapangan untuk kelancaran penagihan lokal
 * (tanpa fitur upload file ke server).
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
        // Kompatibilitas label versi sebelumnya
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
