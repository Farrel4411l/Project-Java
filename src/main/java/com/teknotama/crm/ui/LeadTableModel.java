package com.teknotama.crm.ui;

import com.teknotama.crm.model.Lead;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Model tabel Swing (11 kolom) untuk menampilkan daftar prospek B2B beserta informasi
 * pemilik/pengubah multi-user ({@code assigned_to} / {@code updated_by}) pada {@link javax.swing.JTable}.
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
    public static final int COL_OWNER = 10;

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
            "Kendala Kunjungan",
            "PIC Sales / Update"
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
            case COL_CONTACT -> lead.getPrimaryContact();
            case COL_LOCATION -> safeOrDash(lead.getLocation());
            case COL_CATEGORY -> lead.getServiceCategory() != null ? lead.getServiceCategory().getLabel() : "-";
            case COL_STATUS -> lead.getStatus() != null ? lead.getStatus().getLabel() : "-";
            case COL_FOLLOWUP_DATE -> safeOrDash(lead.getFollowupDate());
            case COL_DOC_STATUS -> lead.getDocStatus() != null ? lead.getDocStatus().getLabel() : "-";
            case COL_BLOCKER -> safeOrDash(lead.getBlockerReason());
            case COL_OWNER -> formatOwnerInfo(lead.getAssignedToName(), lead.getUpdatedByName());
            default -> "";
        };
    }

    private String formatOwnerInfo(String owner, String updater) {
        String o = safeOrDash(owner);
        String u = safeOrDash(updater);
        if ("-".equals(o) && "-".equals(u)) {
            return "-";
        }
        if ("-".equals(u) || o.equalsIgnoreCase(u)) {
            return o;
        }
        return o + " (upd: " + u + ")";
    }

    private String safe(String val) {
        return val == null ? "" : val.trim();
    }

    private String safeOrDash(String val) {
        return (val == null || val.isBlank()) ? "-" : val.trim();
    }
}
