package com.teknotama.crm.dao;

import com.teknotama.crm.config.DatabaseManager;
import com.teknotama.crm.model.DocBillingStatus;
import com.teknotama.crm.model.FollowupLog;
import com.teknotama.crm.model.Lead;
import com.teknotama.crm.model.LeadStatus;
import com.teknotama.crm.model.ServiceCategory;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * <h2>Implementasi PostgreSQL DAO Prospek B2B ({@code leads})</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 3 — Data Access Implementation ({@code com.teknotama.crm.dao}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-001..007}, {@code NFR.TCRM.01-001}, {@code NFR.TCRM.01-004}.</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-003..010}, {@code SRS.TCRM.01-014..018}, {@code UC-01} s.d. {@code UC-06}.</li>
 *     <li><b>Traceability SDD:</b> Section 4.2 (17 kolom + 2 FK + 3 indeks), Section 5.2.3.2, Section 6.1.1 (3NF JOIN).</li>
 *     <li><b>Sintaks &amp; Konsep Java &amp; SQL Kunci:</b>
 *         <ul>
 *             <li>Dual {@code LEFT JOIN users} ({@code ua} untuk pemilik, {@code uu} untuk pengubah terakhir).</li>
 *             <li>Pengurutan prioritas multi-kriteria dengan {@code CASE WHEN ... DATE '9999-12-31'}.</li>
 *             <li>Pencarian {@code ILIKE} khas PostgreSQL (case-insensitive) + {@code COALESCE(col, '')} agar nilai NULL aman dicari.</li>
 *             <li>Dynamic {@code WHERE} clause memakai {@code List&lt;String&gt;} kondisi + indeks parameter {@code ?} berurut.</li>
 *             <li>Binding nilai NULL aman melalui {@code ps.setNull(idx, Types.DATE / Types.INTEGER)} serta Java 17
 *                 {@code instanceof Number n} pada {@code ResultSet.getObject()} demi portabilitas driver PG &amp; H2.</li>
 *         </ul>
 *     </li>
 * </ul>
 */
public class PostgresLeadDao implements LeadDao {

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Urutan prioritas default sesuai SRS.TCRM.01-004:
     * (1) Status aktif bertanggal follow-up paling dekat/lewat di atas ->
     * (2) Status aktif tanpa tanggal ->
     * (3) Status tertutup (Won/Lost) diurutkan berdasarkan updated_at terbaru.
     */
    private static final String DEFAULT_ORDER_BY = """
            ORDER BY
                CASE WHEN l.status IN ('Won', 'Lost') THEN 1 ELSE 0 END ASC,
                CASE WHEN l.status IN ('Won', 'Lost') THEN 1
                     WHEN l.followup_date IS NULL THEN 1
                     ELSE 0 END ASC,
                CASE WHEN l.status IN ('Won', 'Lost') THEN DATE '9999-12-31'
                     ELSE COALESCE(l.followup_date, DATE '9999-12-31') END ASC,
                l.updated_at DESC,
                l.id DESC
            """;

    // LEFT JOIN ganda ke tabel users mengisi nama tampilan assigned_to_name dan updated_by_name tanpa kueri N+1.
    private static final String BASE_SELECT = """
            SELECT l.id, l.company_name, l.pic_name, l.email, l.whatsapp, l.location,
                   l.service_category, l.status, l.followup_date, l.boq_summary,
                   l.blocker_reason, l.doc_status, l.sales_notes,
                   l.assigned_to, ua.full_name AS assigned_to_name,
                   l.updated_by, uu.full_name AS updated_by_name,
                   l.created_at, l.updated_at
            FROM leads l
            LEFT JOIN users ua ON l.assigned_to = ua.id
            LEFT JOIN users uu ON l.updated_by = uu.id
            """;

    private final DatabaseManager databaseManager;

    public PostgresLeadDao(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    @Override
    public List<Lead> findAll() throws SQLException {
        return searchAndFilter(null, null);
    }

    @Override
    public List<Lead> searchAndFilter(String query, LeadStatus statusFilter) throws SQLException {
        String trimmedQuery = trimOrNull(query);
        boolean hasQuery = trimmedQuery != null;
        boolean hasStatus = statusFilter != null;

        // Rakit WHERE secara dinamis tetapi tetap 100% terparameterisasi '?' (tidak pernah menggabungkan input user ke SQL!).
        StringBuilder sql = new StringBuilder(BASE_SELECT);
        List<String> conditions = new ArrayList<>();

        if (hasQuery) {
            // ILIKE (PostgreSQL & H2 PostgreSQL mode) mencocokkan teks tanpa membedakan huruf besar/kecil.
            conditions.add("(l.company_name ILIKE ? OR COALESCE(l.pic_name, '') ILIKE ? OR COALESCE(l.location, '') ILIKE ?)");
        }
        if (hasStatus) {
            conditions.add("l.status = ?");
        }
        if (!conditions.isEmpty()) {
            sql.append(" WHERE ").append(String.join(" AND ", conditions));
        }
        sql.append("\n").append(DEFAULT_ORDER_BY);

        List<Lead> leads = new ArrayList<>();
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (hasQuery) {
                String pattern = "%" + trimmedQuery + "%";
                ps.setString(idx++, pattern);
                ps.setString(idx++, pattern);
                ps.setString(idx++, pattern);
            }
            if (hasStatus) {
                ps.setString(idx, statusFilter.getLabel());
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    leads.add(mapRow(rs));
                }
            }
        }
        return leads;
    }

    @Override
    public Lead insert(Lead lead) throws SQLException {
        String sql = """
                INSERT INTO leads (
                    company_name, pic_name, email, whatsapp, location,
                    service_category, status, followup_date, boq_summary,
                    blocker_reason, doc_status, sales_notes,
                    assigned_to, updated_by, created_at, updated_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())
                """;
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, new String[]{"id"})) {
            bindLeadFields(ps, lead);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    lead.setId(keys.getLong(1));
                }
            }
        }
        return lead;
    }

    @Override
    public boolean update(Lead lead) throws SQLException {
        // Setiap UPDATE otomatis memperbarui updated_by dan stempel waktu updated_at = NOW() di server Supabase (SRS.TCRM.01-009).
        String sql = """
                UPDATE leads
                SET company_name = ?,
                    pic_name = ?,
                    email = ?,
                    whatsapp = ?,
                    location = ?,
                    service_category = ?,
                    status = ?,
                    followup_date = ?,
                    boq_summary = ?,
                    blocker_reason = ?,
                    doc_status = ?,
                    sales_notes = ?,
                    assigned_to = ?,
                    updated_by = ?,
                    updated_at = NOW()
                WHERE id = ?
                """;
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindLeadFields(ps, lead);
            ps.setLong(15, lead.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Lead saveWithLogs(Lead lead, List<FollowupLog> newLogs) throws SQLException {
        String insertLeadSql = """
                INSERT INTO leads (
                    company_name, pic_name, email, whatsapp, location,
                    service_category, status, followup_date, boq_summary,
                    blocker_reason, doc_status, sales_notes,
                    assigned_to, updated_by, created_at, updated_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())
                """;
        String updateLeadSql = """
                UPDATE leads
                SET company_name = ?,
                    pic_name = ?,
                    email = ?,
                    whatsapp = ?,
                    location = ?,
                    service_category = ?,
                    status = ?,
                    followup_date = ?,
                    boq_summary = ?,
                    blocker_reason = ?,
                    doc_status = ?,
                    sales_notes = ?,
                    assigned_to = ?,
                    updated_by = ?,
                    updated_at = NOW()
                WHERE id = ?
                """;
        String insertLogSql = """
                INSERT INTO followup_logs (lead_id, author_id, log_date, note_content, created_at)
                VALUES (?, ?, ?, ?, NOW())
                """;

        long originalId = lead.getId();
        try (Connection conn = databaseManager.getConnection()) {
            // Simpan status auto-commit awal, lalu matikan auto-commit untuk memulai 1 Transaksi Atomik (ACID).
            // Tujuannya: simpan data induk 'leads' dan riwayat anak 'followup_logs' wajib sukses bersama-sama!
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                if (originalId <= 0) {
                    // Cabang 1: Prospek baru -> INSERT ke tabel 'leads' & tangkap primary key SERIAL id yang baru dibuat.
                    try (PreparedStatement ps = conn.prepareStatement(insertLeadSql, new String[]{"id"})) {
                        bindLeadFields(ps, lead);
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (keys.next()) {
                                Object key = keys.getObject(1);
                                if (key instanceof Number n) {
                                    lead.setId(n.longValue());
                                }
                            }
                        }
                    }
                } else {
                    // Cabang 2: Prospek lama -> UPDATE kolom data & perbarui updated_at = NOW() di server.
                    try (PreparedStatement ps = conn.prepareStatement(updateLeadSql)) {
                        bindLeadFields(ps, lead);
                        ps.setLong(15, originalId);
                        ps.executeUpdate();
                    }
                }

                // Cabang 3: Simpan seluruh baris catatan follow-up baru (append-only) menggunakan ID prospek induk di atas.
                if (newLogs != null && !newLogs.isEmpty()) {
                    try (PreparedStatement logPs = conn.prepareStatement(insertLogSql, new String[]{"id"})) {
                        for (FollowupLog log : newLogs) {
                            log.setLeadId(lead.getId());
                            logPs.setLong(1, lead.getId());
                            logPs.setLong(2, log.getAuthorId());
                            LocalDate logDate = log.getLogDate() != null ? log.getLogDate() : LocalDate.now();
                            logPs.setDate(3, Date.valueOf(logDate));
                            logPs.setString(4, log.getNoteContent() != null ? log.getNoteContent().trim() : "");
                            logPs.executeUpdate();
                            try (ResultSet keys = logPs.getGeneratedKeys()) {
                                if (keys.next()) {
                                    Object key = keys.getObject(1);
                                    if (key instanceof Number n) {
                                        log.setId(n.longValue());
                                    }
                                }
                            }
                        }
                    }
                }

                // Seluruh pernyataan INSERT/UPDATE berhasil -> permanenkan transaksi ke PostgreSQL!
                conn.commit();
                return lead;
            } catch (SQLException | RuntimeException ex) {
                // Jika terjadi kegagalan di tengah jalan (misal koneksi putus saat menulis log ke-2),
                // ROLLBACK membatalkan penuh baris 'leads' dan pulihkan ID memori agar tidak muncul duplikat saat klik Simpan ulang.
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }
                lead.setId(originalId);
                throw ex;
            } finally {
                try {
                    conn.setAutoCommit(originalAutoCommit);
                } catch (SQLException ignored) {
                    // Koneksi akan segera ditutup oleh try-with-resources
                }
            }
        }
    }

    @Override
    public boolean delete(long id) throws SQLException {
        // Penghapusan baris leads akan memicu ON DELETE CASCADE pada followup_logs & lead_attachments (SDD 6.1).
        String sql = "DELETE FROM leads WHERE id = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private void bindLeadFields(PreparedStatement ps, Lead lead) throws SQLException {
        ps.setString(1, trimOrNull(lead.getCompanyName()));
        ps.setString(2, trimOrNull(lead.getPicName()));
        ps.setString(3, trimOrNull(lead.getEmail()));
        ps.setString(4, trimOrNull(lead.getWhatsapp()));
        ps.setString(5, trimOrNull(lead.getLocation()));
        ps.setString(6, lead.getServiceCategory().getLabel());
        ps.setString(7, lead.getStatus().getLabel());

        // Konversi string YYYY-MM-DD ke java.sql.Date, atau setNull(Types.DATE) jika opsional pada Won/Lost (BR-02).
        String rawDate = trimOrNull(lead.getFollowupDate());
        if (rawDate == null) {
            ps.setNull(8, Types.DATE);
        } else {
            ps.setDate(8, Date.valueOf(LocalDate.parse(rawDate)));
        }

        ps.setString(9, trimOrNull(lead.getBoqSummary()));
        ps.setString(10, trimOrNull(lead.getBlockerReason()));
        ps.setString(11, (lead.getDocStatus() != null ? lead.getDocStatus() : DocBillingStatus.BELUM_ADA).getLabel());
        ps.setString(12, trimOrNull(lead.getSalesNotes()));

        setNullableInt(ps, 13, lead.getAssignedTo());
        setNullableInt(ps, 14, lead.getUpdatedBy());
    }

    private static void setNullableInt(PreparedStatement ps, int idx, Long val) throws SQLException {
        if (val == null || val <= 0) {
            ps.setNull(idx, Types.INTEGER);
        } else {
            ps.setInt(idx, val.intValue());
        }
    }

    protected static String trimOrNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /** Memetakan satu baris {@link ResultSet} (termasuk hasil {@code LEFT JOIN users}) menjadi objek {@link Lead}. */
    protected Lead mapRow(ResultSet rs) throws SQLException {
        Lead lead = new Lead();
        lead.setId(rs.getLong("id"));
        lead.setCompanyName(rs.getString("company_name"));
        lead.setPicName(rs.getString("pic_name"));
        lead.setEmail(rs.getString("email"));
        lead.setWhatsapp(rs.getString("whatsapp"));
        lead.setLocation(rs.getString("location"));
        lead.setServiceCategory(ServiceCategory.fromLabel(rs.getString("service_category")));
        lead.setStatus(LeadStatus.fromLabel(rs.getString("status")));

        Date followup = rs.getDate("followup_date");
        lead.setFollowupDate(followup != null ? followup.toLocalDate().toString() : null);

        lead.setBoqSummary(rs.getString("boq_summary"));
        lead.setBlockerReason(rs.getString("blocker_reason"));
        lead.setDocStatus(DocBillingStatus.fromLabel(rs.getString("doc_status")));
        lead.setSalesNotes(rs.getString("sales_notes"));

        // getObject + instanceof Number mencegah NullPointerException bila kolom FK bernilai SQL NULL sekaligus aman untuk Integer/Long.
        Object assignedObj = rs.getObject("assigned_to");
        lead.setAssignedTo(assignedObj instanceof Number n ? n.longValue() : null);
        lead.setAssignedToName(rs.getString("assigned_to_name"));

        Object updatedObj = rs.getObject("updated_by");
        lead.setUpdatedBy(updatedObj instanceof Number n ? n.longValue() : null);
        lead.setUpdatedByName(rs.getString("updated_by_name"));

        Timestamp createdTs = rs.getTimestamp("created_at");
        lead.setCreatedAt(createdTs != null ? createdTs.toLocalDateTime().format(TS_FMT) : rs.getString("created_at"));

        Timestamp updatedTs = rs.getTimestamp("updated_at");
        lead.setUpdatedAt(updatedTs != null ? updatedTs.toLocalDateTime().format(TS_FMT) : rs.getString("updated_at"));
        return lead;
    }
}
