package com.teknotama.crm.model;

/**
 * <h2>Enumerasi 6 Kategori Layanan Standar PT Teknotama Prakarsa Mulia</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 3 — Domain Model / Static Enum ({@code com.teknotama.crm.model}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-002}, acuan dokumen {@code DOK.01-001}.</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-008} (validasi 6 kategori standar), Aturan Bisnis {@code BR-04}.</li>
 *     <li><b>Traceability SDD:</b> Section 4.2, Section 5.2.3.1, Section 6.1.2 (Static Data).</li>
 *     <li><b>Sintaks &amp; Konsep Java Kunci:</b>
 *         Enum tipe-aman (*type-safe*) mencegah salah ketik kategori di form Swing maupun kueri SQL,
 *         dengan {@code toString()} mengembalikan label ramah pembaca untuk komponen {@code JComboBox&lt;ServiceCategory&gt;}.</li>
 * </ul>
 */
public enum ServiceCategory {
    FIBER_LAN("Fiber Optic & LAN Cat6/Cat6A"),
    SERVER_RACK_DC("Server, Rack & Data Center"),
    FIREWALL_VPN("Firewall Security & VPN"),
    IP_CCTV_ACCESS("IP CCTV & Access Control"),
    ENTERPRISE_WIFI("Enterprise Wi-Fi & Heatmap"),
    MANAGED_IT_NOC("Managed IT & NOC 24/7");

    private final String label;

    ServiceCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * Mengubah teks label dari database atau UI menjadi enum {@link ServiceCategory}.
     *
     * @param label teks kategori layanan
     * @return enum kategori yang sesuai, atau {@link #FIBER_LAN} bila null/kosong
     */
    public static ServiceCategory fromLabel(String label) {
        if (label == null || label.isBlank()) {
            return FIBER_LAN;
        }
        String normalized = label.trim();
        for (ServiceCategory category : values()) {
            if (category.label.equalsIgnoreCase(normalized) || category.name().equalsIgnoreCase(normalized)) {
                return category;
            }
        }
        throw new IllegalArgumentException("Kategori layanan tidak dikenali: " + label);
    }

    @Override
    public String toString() {
        return label;
    }
}
