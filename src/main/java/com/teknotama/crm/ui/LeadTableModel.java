package com.teknotama.crm.ui;

import com.teknotama.crm.model.Lead;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Model tabel Swing untuk menampilkan daftar prospek B2B pada {@link javax.swing.JTable}
 * sesuai SRS.TCRM.01-002 dan SDD Section 5.2.1.1.
 */
public class LeadTableModel extends AbstractTableModel {

    public static final int COL_ID = 0;
    public static final int COL_COMPANY = 1;
    public static final int COL_PIC = 2;
    public static final int COL_CONTACT = 3;
    public static final int COL_LOCATION = 4;
    public static final int COL_CATEGORY = 5;
    public static final int COL_STATUS = 6;
    public static final int COL_FOLLOWUP_DATE = 7;
    public static final int COL_DOC_STATUS = 8;
    public static final int COL_BLOCKER = 9;

    private static final String[] COLUMNS = {
            "ID",
            "Perusahaan",
            "Nama PIC",
            "Kontak (WA / Email)",
            "Lokasi",
            "Kategori Layanan",
            "Status",
            "Jadwal Follow-Up",
            "Status Dokumentasi",
            "Kendala Kunjungan"
    };

    private final List<Lead> rows = new ArrayList<>();

    public void setLeads(List<Lead> leads) {
        rows.clear();
        if (leads != null) {
            rows.addAll(leads);
        }
        fireTableDataChanged();
    }

    public List<Lead> getLeads() {
        return Collections.unmodifiableList(rows);
    }

    public Lead getLeadAt(int modelRow) {
        if (modelRow < 0 || modelRow >= rows.size()) {
            return null;
        }
        return rows.get(modelRow);
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        if (columnIndex == COL_ID) {
            return Long.class;
        }
        return String.class;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Lead lead = rows.get(rowIndex);
        return switch (columnIndex) {
            case COL_ID -> lead.getId();
            case COL_COMPANY -> safe(lead.getCompanyName());
            case COL_PIC -> safe(lead.getPicName());
            case COL_CONTACT -> formatContact(lead.getWhatsapp(), lead.getEmail());
            case COL_LOCATION -> safeOrDash(lead.getLocation());
            case COL_CATEGORY -> lead.getServiceCategory() != null ? lead.getServiceCategory().getLabel() : "-";
            case COL_STATUS -> lead.getStatus() != null ? lead.getStatus().getLabel() : "-";
            case COL_FOLLOWUP_DATE -> safeOrDash(lead.getFollowupDate());
            case COL_DOC_STATUS -> lead.getDocStatus() != null ? lead.getDocStatus().getLabel() : "-";
            case COL_BLOCKER -> safeOrDash(lead.getBlockerReason());
            default -> "";
        };
    }

    private String formatContact(String whatsapp, String email) {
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

    private String safe(String val) {
        return val == null ? "" : val.trim();
    }

    private String safeOrDash(String val) {
        return (val == null || val.isBlank()) ? "-" : val.trim();
    }
}
