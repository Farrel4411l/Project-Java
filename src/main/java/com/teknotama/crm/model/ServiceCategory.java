package com.teknotama.crm.model;

/**
 * Enumerasi kategori layanan IT B2B PT Teknotama Prakarsa Mulia.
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
     * @return enum kategori yang sesuai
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
