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
 * Implementasi PostgreSQL (dan kompatibel H2 PostgreSQL Mode) untuk {@link FollowupLogDao}
 * menggunakan 100% {@link PreparedStatement} dan JOIN ke {@code users}.
 */
public class PostgresFollowupLogDao implements FollowupLogDao {

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final DatabaseManager databaseManager;

    public PostgresFollowupLogDao(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    @Override
    public List<FollowupLog> findByLeadId(long leadId) throws SQLException {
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
