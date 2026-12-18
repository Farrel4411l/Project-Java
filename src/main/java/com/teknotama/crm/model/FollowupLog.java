package com.teknotama.crm.model;

import java.time.LocalDate;

/**
 * Entitas POJO untuk satu baris riwayat komunikasi/follow-up kronologis pada tabel {@code followup_logs}.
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
     * Memformat entri log kronologis lengkap dengan tanggal dan nama anggota tim penulis log.
     */
    public String formatTimelineEntry() {
        String datePart = logDate != null ? logDate.toString() : "-";
        String authorPart = (authorName != null && !authorName.isBlank()) ? authorName.trim() : "Tim Marketing";
        String bodyPart = noteContent != null ? noteContent.trim() : "";
        return "[" + datePart + " | " + authorPart + "] " + bodyPart;
    }
}
