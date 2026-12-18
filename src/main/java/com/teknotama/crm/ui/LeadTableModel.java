package com.teknotama.crm.ui;

import com.teknotama.crm.model.Lead;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * <h2>Table Model Swing 11 Kolom Prospek B2B (Pola MVC JTable)</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 1 — UI Data Model ({@code com.teknotama.crm.ui}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-001}, {@code UR.TCRM.01-002}, {@code UR.TCRM.01-009}.</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-003} (tampil kolom termasuk {@code assigned_to}/{@code updated_by}), {@code SRS.TCRM.01-021} (sorting {@code TableRowSorter}).</li>
 *     <li><b>Traceability SDD:</b> Section 5.2.1.1 ({@code LeadTableModel}), Section 6.2 (Transient Data).</li>
 *     <li><b>Sintaks &amp; Konsep Java Swing Kunci:</b>
 *         <ul>
 *             <li>Ekstensi {@link AbstractTableModel} memisahkan data dari komponen tampilan {@code JTable} (pola MVC).</li>
 *             <li>{@link #fireTableDataChanged()} memberi sinyal otomatis ke {@code JTable} dan {@code TableRowSorter}
 *                 untuk menggambar ulang baris setelah sinkronisasi cloud.</li>
 *             <li>Override {@link #getColumnClass(int)} mengembalikan {@code Long.class} untuk kolom {@code COL_ID}
 *                 agar {@code TableRowSorter} mengurutkan ID secara numerik (1, 2, 10), bukan alfabetis ("1", "10", "2").</li>
 *             <li>Java 17 {@code switch} expression ({@code case X -> ...}) pada {@link #getValueAt(int, int)}.</li>
 *         </ul>
 *     </li>
 * </ul>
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

    /** Mengganti seluruh isi baris model dengan hasil kueri terbaru lalu memicu refresh visual {@code JTable}. */
    public void setLeads(List<Lead> leads) {
        rows.clear();
        if (leads != null) {
            rows.addAll(leads);
        }
        fireTableDataChanged();
    }

    /** Mengembalikan salinan read-only daftar prospek yang sedang tampil (dipakai oleh Ekspor CSV). */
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
        // Penting agar TableRowSorter memakai Comparator angka pada kolom ID dan StatusCellRenderer membaca tipe tepat.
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

    // Menampilkan pemilik; bila diubah oleh rekan tim berbeda, tampilkan indikator "(upd: NamaPengubah)".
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
