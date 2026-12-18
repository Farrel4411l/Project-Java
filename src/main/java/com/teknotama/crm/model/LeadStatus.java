package com.teknotama.crm.model;

/**
 * <h2>Enumerasi 6 Tahapan Status Pipeline (Ala Trello / Redmine)</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 3 — Domain Model / Static Enum ({@code com.teknotama.crm.model}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-003}, {@code UR.TCRM.01-008}.</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-011} (tepat 6 tahapan), {@code SRS.TCRM.01-012}, {@code SRS.TCRM.01-019}, {@code BR-02}, {@code BR-03}.</li>
 *     <li><b>Traceability SDD:</b> Section 4.2, Section 5.2.3.1, Section 6.1.2 (Static Data), Appendix B.2 (State-Transition Diagram).</li>
 *     <li><b>Sintaks &amp; Konsep Java Kunci:</b>
 *         {@code enum} dengan atribut {@code final String label}, konstruktor private implisit,
 *         {@code isClosed()} untuk pemisahan aturan bisnis aktif vs tertutup, serta static factory {@code fromLabel()}.</li>
 * </ul>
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

    /** Mengembalikan {@code true} apabila prospek berstatus akhir ({@code Won} atau {@code Lost}) sesuai {@code BR-02}/{@code BR-03}. */
    public boolean isClosed() {
        return this == WON || this == LOST;
    }

    /**
     * Mengubah teks label dari basis data atau UI menjadi konstanta enum {@link LeadStatus}.
     *
     * @param label teks status seperti {@code "New Lead"} atau {@code "Site Survey"}
     * @return enum yang cocok, atau {@link #NEW_LEAD} bila null/kosong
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
