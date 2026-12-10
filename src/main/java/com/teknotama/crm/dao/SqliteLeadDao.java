package com.teknotama.crm.dao;

import com.teknotama.crm.config.DatabaseManager;
import com.teknotama.crm.model.DocBillingStatus;
import com.teknotama.crm.model.Lead;
import com.teknotama.crm.model.LeadStatus;
import com.teknotama.crm.model.ServiceCategory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi SQLite untuk {@link LeadDao} menggunakan {@link PreparedStatement}.
 */
public class SqliteLeadDao implements LeadDao {

    /**
     * Urutan prioritas default (SRS.TCRM.01-003):
     * 1. Status aktif bertanggal follow-up paling dekat/lewat di atas.
     * 2. Status aktif tanpa tanggal follow-up (urutan pembaruan/input terbaru).
     * 3. Status tertutup (Won/Lost) diurutkan berdasarkan updated_at terbaru.
     */
    private static final String DEFAULT_ORDER_BY = """
            ORDER BY
                CASE WHEN status IN ('Won', 'Lost') THEN 1 ELSE 0 END ASC,
                CASE WHEN status IN ('Won', 'Lost') THEN 1
                     WHEN followup_date IS NULL OR TRIM(followup_date) = '' THEN 1
                     ELSE 0 END ASC,
                CASE WHEN status IN ('Won', 'Lost') THEN '' ELSE COALESCE(followup_date, '') END ASC,
                updated_at DESC,
                id DESC
            """;

    private static final String BASE_SELECT = """
            SELECT id, company_name, pic_name, email, whatsapp, location,
                   service_category, status, followup_date, boq_summary,
                   blocker_reason, doc_status, sales_notes, created_at, updated_at
            FROM leads
            """;

    private final DatabaseManager databaseManager;

    public SqliteLeadDao(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    @Override
    public List<Lead> findAll() throws SQLException {
        String sql = BASE_SELECT + "\n" + DEFAULT_ORDER_BY;
        List<Lead> leads = new ArrayList<>();
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                leads.add(mapRow(rs));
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
                    created_at, updated_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, datetime('now', 'localtime'), datetime('now', 'localtime'))
                """;
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, trimOrNull(lead.getCompanyName()));
            ps.setString(2, trimOrNull(lead.getPicName()));
            ps.setString(3, trimOrNull(lead.getEmail()));
            ps.setString(4, trimOrNull(lead.getWhatsapp()));
            ps.setString(5, trimOrNull(lead.getLocation()));
            ps.setString(6, lead.getServiceCategory().getLabel());
            ps.setString(7, lead.getStatus().getLabel());
            ps.setString(8, trimOrNull(lead.getFollowupDate()));
            ps.setString(9, trimOrNull(lead.getBoqSummary()));
            ps.setString(10, trimOrNull(lead.getBlockerReason()));
            ps.setString(11, (lead.getDocStatus() != null ? lead.getDocStatus() : DocBillingStatus.BELUM_ADA).getLabel());
            ps.setString(12, trimOrNull(lead.getSalesNotes()));

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    lead.setId(keys.getLong(1));
                }
            }
        }
        return lead;
    }

    protected static String trimOrNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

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
        lead.setFollowupDate(rs.getString("followup_date"));
        lead.setBoqSummary(rs.getString("boq_summary"));
        lead.setBlockerReason(rs.getString("blocker_reason"));
        lead.setDocStatus(DocBillingStatus.fromLabel(rs.getString("doc_status")));
        lead.setSalesNotes(rs.getString("sales_notes"));
        lead.setCreatedAt(rs.getString("created_at"));
        lead.setUpdatedAt(rs.getString("updated_at"));
        return lead;
    }
}
