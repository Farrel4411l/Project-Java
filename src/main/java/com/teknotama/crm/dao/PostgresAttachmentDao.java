package com.teknotama.crm.dao;

import com.teknotama.crm.config.DatabaseManager;
import com.teknotama.crm.model.LeadAttachment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * <h2>Implementasi PostgreSQL DAO Metadata Lampiran Foto ({@code lead_attachments})</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 3 — Data Access Implementation ({@code com.teknotama.crm.dao}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-006}, {@code NFR.TCRM.01-001}, {@code NFR.TCRM.01-004}.</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-016}, {@code SRS.TCRM.01-010}, {@code UC-05}, {@code BR-07}.</li>
 *     <li><b>Traceability SDD:</b> Section 4.4 (indeks {@code idx_attachments_lead_id(lead_id, uploaded_at DESC)}), Section 5.2.3, Section 6.1.</li>
 *     <li><b>Sintaks &amp; Konsep Java &amp; SQL Kunci:</b>
 *         100% {@link PreparedStatement} &amp; {@code try-with-resources}, {@code LEFT JOIN users} untuk nama pengunggah
 *         ({@code uploaded_by_name}), pengambilan kunci otomatis {@code new String[]{"id"}} yang kompatibel dengan PostgreSQL dan H2,
 *         serta pemetaan {@code Timestamp} aman ke string waktu lokal.</li>
 * </ul>
 */
public class PostgresAttachmentDao implements AttachmentDao {

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final DatabaseManager databaseManager;

    public PostgresAttachmentDao(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    @Override
    public List<LeadAttachment> findByLeadId(long leadId) throws SQLException {
        String sql = """
                SELECT a.id, a.lead_id, a.uploaded_by, u.full_name AS uploaded_by_name,
                       a.file_name, a.mime_type, a.file_size_bytes, a.storage_bucket,
                       a.storage_path, a.caption, a.uploaded_at
                FROM lead_attachments a
                LEFT JOIN users u ON a.uploaded_by = u.id
                WHERE a.lead_id = ?
                ORDER BY a.uploaded_at DESC, a.id DESC
                """;
        List<LeadAttachment> attachments = new ArrayList<>();
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, leadId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    attachments.add(mapRow(rs));
                }
            }
        }
        return attachments;
    }

    @Override
    public LeadAttachment insert(LeadAttachment attachment) throws SQLException {
        String sql = """
                INSERT INTO lead_attachments (
                    lead_id, uploaded_by, file_name, mime_type, file_size_bytes,
                    storage_bucket, storage_path, caption, uploaded_at
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW())
                """;
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, new String[]{"id"})) {
            ps.setLong(1, attachment.getLeadId());
            ps.setLong(2, attachment.getUploadedBy());
            ps.setString(3, safeTrim(attachment.getFileName()));
            ps.setString(4, safeTrim(attachment.getMimeType()));
            ps.setLong(5, attachment.getFileSizeBytes());
            String bucket = safeTrim(attachment.getStorageBucket());
            ps.setString(6, bucket.isEmpty() ? "lead-docs" : bucket);
            ps.setString(7, safeTrim(attachment.getStoragePath()));
            String caption = attachment.getCaption();
            if (caption == null || caption.isBlank()) {
                ps.setNull(8, Types.VARCHAR);
            } else {
                ps.setString(8, caption.trim());
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    Object key = keys.getObject(1);
                    if (key instanceof Number n) {
                        attachment.setId(n.longValue());
                    }
                }
            }
        }
        return attachment;
    }

    @Override
    public boolean delete(long id) throws SQLException {
        String sql = "DELETE FROM lead_attachments WHERE id = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private LeadAttachment mapRow(ResultSet rs) throws SQLException {
        LeadAttachment att = new LeadAttachment();
        att.setId(rs.getLong("id"));
        att.setLeadId(rs.getLong("lead_id"));
        att.setUploadedBy(rs.getLong("uploaded_by"));
        att.setUploadedByName(rs.getString("uploaded_by_name"));
        att.setFileName(rs.getString("file_name"));
        att.setMimeType(rs.getString("mime_type"));
        att.setFileSizeBytes(rs.getLong("file_size_bytes"));
        att.setStorageBucket(rs.getString("storage_bucket"));
        att.setStoragePath(rs.getString("storage_path"));
        att.setCaption(rs.getString("caption"));
        Timestamp ts = rs.getTimestamp("uploaded_at");
        att.setUploadedAt(ts != null ? ts.toLocalDateTime().format(TS_FMT) : rs.getString("uploaded_at"));
        return att;
    }

    private static String safeTrim(String val) {
        return val == null ? "" : val.trim();
    }
}
