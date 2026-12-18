package com.teknotama.crm.model;

import java.time.LocalDate;

/**
 * <h2>Entitas Model Riwayat Komunikasi Multi-User ({@code followup_logs})</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 3 — Domain Model ({@code com.teknotama.crm.model}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-004} (riwayat bertanggal terstruktur per pengguna), {@code UR.TCRM.01-008} (pemasok konteks AI #1).</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-013} (simpan riwayat tanpa menimpa catatan lama), {@code SRS.TCRM.01-021}.</li>
 *     <li><b>Traceability SDD:</b> Section 4.3 (Tabel {@code followup_logs}), Section 5.2.3.1, Section 6.1.1.</li>
 *     <li><b>Sintaks &amp; Konsep Java Kunci:</b>
 *         Penggunaan {@link LocalDate} (API waktu modern Java 8+ tanpa zona jam ambigu untuk kolom {@code DATE})
 *         serta pemetaan relasi 3NF menuju dua induk ({@code leadId} -&gt; {@code leads}, {@code authorId} -&gt; {@code users}).</li>
 * </ul>
 */
public class FollowupLog {

    private long id;
    private long leadId;
    private long authorId;
    private String authorName;
    private LocalDate logDate;
    private String noteContent;
    private String createdAt;

    public FollowupLog() {
        this.logDate = LocalDate.now();
    }

    public FollowupLog(long leadId, long authorId, String authorName, LocalDate logDate, String noteContent) {
        this.leadId = leadId;
        this.authorId = authorId;
        this.authorName = authorName;
        this.logDate = logDate != null ? logDate : LocalDate.now();
        this.noteContent = noteContent;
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

    public long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(long authorId) {
        this.authorId = authorId;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public LocalDate getLogDate() {
        return logDate;
    }

    public void setLogDate(LocalDate logDate) {
        this.logDate = logDate;
    }

    public String getNoteContent() {
        return noteContent;
    }

    public void setNoteContent(String noteContent) {
        this.noteContent = noteContent;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Memformat entri log kronologis berformat {@code [YYYY-MM-DD | Nama Penulis] isi catatan}
     * untuk timeline UI dan konteks prompt Gemini AI #1.
     */
    public String formatTimelineEntry() {
        String datePart = logDate != null ? logDate.toString() : "-";
        String authorPart = (authorName != null && !authorName.isBlank()) ? authorName.trim() : "Tim Marketing";
        String bodyPart = noteContent != null ? noteContent.trim() : "";
        return "[" + datePart + " | " + authorPart + "] " + bodyPart;
    }
}
