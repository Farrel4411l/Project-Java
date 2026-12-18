package com.teknotama.crm.model;

import java.util.Locale;

/**
 * <h2>Entitas Model Metadata Lampiran Foto Bukti ({@code lead_attachments} — Two-Tier Storage)</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 3 — Domain Model ({@code com.teknotama.crm.model}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-006}, {@code NFR.TCRM.01-001} (pemisahan biner di Object Storage &amp; metadata di DB).</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-016}, {@code UC-05}, Aturan Bisnis {@code BR-07} (maks. 5 MB, 0 {@code BYTEA}).</li>
 *     <li><b>Traceability SDD:</b> Section 4.4 (Tabel {@code lead_attachments} — 10 kolom), Section 5.2.3, Section 6.1.</li>
 *     <li><b>Sintaks &amp; Konsep Java Kunci:</b>
 *         POJO metadata relasional 3NF yang hanya menyimpan pointer {@code storagePath} &amp; {@code storageBucket} menuju private bucket
 *         Supabase Storage (bukan array {@code byte[]}), serta pemformatan ukuran adaptif {@link #getFormattedSize()} dengan {@link Locale#US}.</li>
 * </ul>
 */
public class LeadAttachment {

    private long id;
    private long leadId;
    private long uploadedBy;
    private String uploadedByName;
    private String fileName;
    private String mimeType;
    private long fileSizeBytes;
    private String storageBucket;
    private String storagePath;
    private String caption;
    private String uploadedAt;

    public LeadAttachment() {
        this.storageBucket = "lead-docs";
    }

    public LeadAttachment(
            long leadId,
            long uploadedBy,
            String fileName,
            String mimeType,
            long fileSizeBytes,
            String storageBucket,
            String storagePath,
            String caption
    ) {
        this.leadId = leadId;
        this.uploadedBy = uploadedBy;
        this.fileName = fileName;
        this.mimeType = mimeType;
        this.fileSizeBytes = fileSizeBytes;
        this.storageBucket = (storageBucket == null || storageBucket.isBlank()) ? "lead-docs" : storageBucket.trim();
        this.storagePath = storagePath;
        this.caption = caption;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getLeadId() {
        return leadId;
    }

    public void setLeadId(long leadId) {
        this.leadId = leadId;
    }

    public long getUploadedBy() {
        return uploadedBy;
    }

    public void setUploadedBy(long uploadedBy) {
        this.uploadedBy = uploadedBy;
    }

    public String getUploadedByName() {
        return uploadedByName;
    }

    public void setUploadedByName(String uploadedByName) {
        this.uploadedByName = uploadedByName;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public long getFileSizeBytes() {
        return fileSizeBytes;
    }

    public void setFileSizeBytes(long fileSizeBytes) {
        this.fileSizeBytes = fileSizeBytes;
    }

    public String getStorageBucket() {
        return storageBucket;
    }

    public void setStorageBucket(String storageBucket) {
        this.storageBucket = storageBucket;
    }

    public String getStoragePath() {
        return storagePath;
    }

    public void setStoragePath(String storagePath) {
        this.storagePath = storagePath;
    }

    public String getCaption() {
        return caption;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }

    public String getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(String uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    /**
     * Memformat ukuran berkas byte ke satuan mudah dibaca manusia ({@code B}, {@code KB}, atau {@code MB}).
     */
    public String getFormattedSize() {
        if (fileSizeBytes <= 0) {
            return "0 B";
        }
        if (fileSizeBytes < 1024) {
            return fileSizeBytes + " B";
        }
        if (fileSizeBytes < 1024L * 1024L) {
            return String.format(Locale.US, "%.1f KB", fileSizeBytes / 1024.0);
        }
        return String.format(Locale.US, "%.2f MB", fileSizeBytes / (1024.0 * 1024.0));
    }
}
