package com.teknotama.crm.model;

/**
 * <h2>Entitas Model Prospek B2B ({@code leads} — 17 Kolom + Relasi 3NF)</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 3 — Domain Model ({@code com.teknotama.crm.model}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-001..006} (data prospek, pipeline, kendala, status dokumentasi penagihan).</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-003..015}, {@code BR-01} s.d. {@code BR-04}.</li>
 *     <li><b>Traceability SDD:</b> Section 4.2 (Tabel {@code leads} 17 kolom + 2 FK {@code assigned_to}/{@code updated_by}), Section 5.2.3.1, Section 6.1.1.</li>
 *     <li><b>Sintaks &amp; Konsep Java Kunci:</b>
 *         Pemakaian primitif {@code long} untuk PK wajib {@code id} vs kelas pembungkus (<i>wrapper</i>) {@code Long}
 *         untuk FK nullable {@code assignedTo} dan {@code updatedBy} agar mendukung {@code ON DELETE SET NULL},
 *         serta field turunan hasil {@code LEFT JOIN users} ({@code assignedToName}, {@code updatedByName}).</li>
 * </ul>
 */
public class Lead {
    private long id;
    private String companyName;
    private String picName;
    private String email;
    private String whatsapp;
    private String location;
    private ServiceCategory serviceCategory;
    private LeadStatus status;
    // Disimpan sebagai String YYYY-MM-DD pada POJO agar LeadValidator dapat mendeteksi format tanggal cacat sebelum ke DB.
    private String followupDate;
    private String boqSummary;
    private String blockerReason;
    private DocBillingStatus docStatus;
    private String salesNotes;
    // Foreign Key nullable ke tabel users (null diizinkan jika akun pemilik dihapus -> ON DELETE SET NULL).
    private Long assignedTo;
    private Long updatedBy;
    // Field tampilan non-persisten yang diisi oleh PostgresLeadDao lewat LEFT JOIN users.
    private String assignedToName;
    private String updatedByName;
    private String createdAt;
    private String updatedAt;

    /** Menginisialisasi nilai bawaan enumerasi sesuai default skema SQL ({@code New Lead}, {@code Belum Ada Pekerjaan Lapangan}). */
    public Lead() {
        this.serviceCategory = ServiceCategory.FIBER_LAN;
        this.status = LeadStatus.NEW_LEAD;
        this.docStatus = DocBillingStatus.BELUM_ADA;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getPicName() {
        return picName;
    }

    public void setPicName(String picName) {
        this.picName = picName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getWhatsapp() {
        return whatsapp;
    }

    public void setWhatsapp(String whatsapp) {
        this.whatsapp = whatsapp;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public ServiceCategory getServiceCategory() {
        return serviceCategory;
    }

    public void setServiceCategory(ServiceCategory serviceCategory) {
        this.serviceCategory = serviceCategory;
    }

    public LeadStatus getStatus() {
        return status;
    }

    public void setStatus(LeadStatus status) {
        this.status = status;
    }

    public String getFollowupDate() {
        return followupDate;
    }

    public void setFollowupDate(String followupDate) {
        this.followupDate = followupDate;
    }

    public String getBoqSummary() {
        return boqSummary;
    }

    public void setBoqSummary(String boqSummary) {
        this.boqSummary = boqSummary;
    }

    public String getBlockerReason() {
        return blockerReason;
    }

    public void setBlockerReason(String blockerReason) {
        this.blockerReason = blockerReason;
    }

    public DocBillingStatus getDocStatus() {
        return docStatus;
    }

    public void setDocStatus(DocBillingStatus docStatus) {
        this.docStatus = docStatus;
    }

    public String getSalesNotes() {
        return salesNotes;
    }

    public void setSalesNotes(String salesNotes) {
        this.salesNotes = salesNotes;
    }

    public Long getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(Long assignedTo) {
        this.assignedTo = assignedTo;
    }

    public Long getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(Long updatedBy) {
        this.updatedBy = updatedBy;
    }

    public String getAssignedToName() {
        return assignedToName;
    }

    public void setAssignedToName(String assignedToName) {
        this.assignedToName = assignedToName;
    }

    public String getUpdatedByName() {
        return updatedByName;
    }

    public void setUpdatedByName(String updatedByName) {
        this.updatedByName = updatedByName;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Mengembalikan ringkasan kontak aktif prospek (WhatsApp dan/atau Email) untuk kolom ringkas tabel utama.
     */
    public String getPrimaryContact() {
        boolean hasWa = whatsapp != null && !whatsapp.isBlank();
        boolean hasEmail = email != null && !email.isBlank();
        if (hasWa && hasEmail) {
            return whatsapp.trim() + " / " + email.trim();
        }
        if (hasWa) {
            return whatsapp.trim();
        }
        if (hasEmail) {
            return email.trim();
        }
        return "-";
    }
}
