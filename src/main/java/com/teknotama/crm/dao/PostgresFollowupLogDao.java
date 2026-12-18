package com.teknotama.crm.dao;

import com.teknotama.crm.config.DatabaseManager;
import com.teknotama.crm.model.FollowupLog;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * <h2>Implementasi PostgreSQL DAO Riwayat Follow-Up ({@code followup_logs})</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 3 — Data Access Implementation ({@code com.teknotama.crm.dao}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-004}, {@code UR.TCRM.01-008}, {@code NFR.TCRM.01-001}, {@code NFR.TCRM.01-004}.</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-013}, {@code SRS.TCRM.01-020}, {@code UC-03}, {@code UC-06}.</li>
 *     <li><b>Traceability SDD:</b> Section 4.3 (indeks {@code idx_logs_lead_id(lead_id, log_date DESC)}), Section 5.2.3.2, Section 6.1.1.</li>
 *     <li><b>Sintaks &amp; Konsep Java &amp; SQL Kunci:</b>
 *         {@code INNER JOIN users} mengambil nama penulis ({@code author_name}) dari {@code author_id},
 *         pengurutan {@code ORDER BY fl.log_date DESC, fl.id DESC} memanfaatkan indeks {@code idx_logs_lead_id},
 *         serta konversi {@code java.sql.Date.valueOf(LocalDate)} dan {@code Date.toLocalDate()}.</li>
 * </ul>
 */
public class PostgresFollowupLogDao implements FollowupLogDao {

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final DatabaseManager databaseManager;

    public PostgresFollowupLogDao(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    @Override
    public List<FollowupLog> findByLeadId(long leadId) throws SQLException {
        // JOIN users agar setiap baris log langsung membawa nama asli anggota tim pembuat catatan.
        String sql = """
                SELECT fl.id, fl.lead_id, fl.author_id, u.full_name AS author_name,
                       fl.log_date, fl.note_content, fl.created_at
                FROM followup_logs fl
                JOIN users u ON fl.author_id = u.id
                WHERE fl.lead_id = ?
                ORDER BY fl.log_date DESC, fl.id DESC
                """;
        List<FollowupLog> logs = new ArrayList<>();
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, leadId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapRow(rs));
                }
            }
        }
        return logs;
    }

    @Override
    public FollowupLog insertLog(FollowupLog log) throws SQLException {
        String sql = """
                INSERT INTO followup_logs (lead_id, author_id, log_date, note_content, created_at)
                VALUES (?, ?, ?, ?, NOW())
                """;
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, new String[]{"id"})) {
            ps.setLong(1, log.getLeadId());
            ps.setLong(2, log.getAuthorId());
            LocalDate logDate = log.getLogDate() != null ? log.getLogDate() : LocalDate.now();
            ps.setDate(3, Date.valueOf(logDate));
            ps.setString(4, log.getNoteContent() != null ? log.getNoteContent().trim() : "");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    log.setId(keys.getLong(1));
                }
            }
        }
        return log;
    }

    private FollowupLog mapRow(ResultSet rs) throws SQLException {
        FollowupLog log = new FollowupLog();
        log.setId(rs.getLong("id"));
        log.setLeadId(rs.getLong("lead_id"));
        log.setAuthorId(rs.getLong("author_id"));
        log.setAuthorName(rs.getString("author_name"));
        Date d = rs.getDate("log_date");
        log.setLogDate(d != null ? d.toLocalDate() : null);
        log.setNoteContent(rs.getString("note_content"));
        Timestamp ts = rs.getTimestamp("created_at");
        log.setCreatedAt(ts != null ? ts.toLocalDateTime().format(TS_FMT) : rs.getString("created_at"));
        return log;
    }
}
