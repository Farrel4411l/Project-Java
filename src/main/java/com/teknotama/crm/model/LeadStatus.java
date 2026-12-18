package com.teknotama.crm.model;

/**
 * Enumerasi tahapan status pipeline prospek B2B PT Teknotama Prakarsa Mulia.
 */
public enum LeadStatus {
    NEW_LEAD("New Lead"),
    CONTACTED("Contacted"),
    SITE_SURVEY("Site Survey"),
    QUOTATION("Quotation"),
    WON("Won"),
    LOST("Lost");

    private final String label;

    LeadStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public boolean isClosed() {
        return this == WON || this == LOST;
    }

    /**
     * Mengubah teks label dari database atau UI menjadi enum {@link LeadStatus}.
     *
     * @param label teks status seperti "New Lead" atau "Site Survey"
     * @return enum yang cocok, atau {@link #NEW_LEAD} jika null/kosong
     */
    public static LeadStatus fromLabel(String label) {
        if (label == null || label.isBlank()) {
            return NEW_LEAD;
        }
        String normalized = label.trim();
        for (LeadStatus status : values()) {
            if (status.label.equalsIgnoreCase(normalized) || status.name().equalsIgnoreCase(normalized)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Status pipeline tidak dikenali: " + label);
    }

    @Override
    public String toString() {
        return label;
    }
}
