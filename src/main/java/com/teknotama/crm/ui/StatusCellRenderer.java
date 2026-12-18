package com.teknotama.crm.ui;

import com.teknotama.crm.model.Lead;
import com.teknotama.crm.model.LeadStatus;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Custom {@link javax.swing.table.TableCellRenderer} untuk memberi warna pembeda tiap status pipeline
 * serta menyorot merah halus pada jadwal follow-up yang sudah lewat atau jatuh tempo hari ini (BR-03).
 */
public class StatusCellRenderer extends DefaultTableCellRenderer {

    private static final DateTimeFormatter STRICT_DATE =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private static final Color OVERDUE_BG = new Color(0xFE, 0xE2, 0xE2);
    private static final Color OVERDUE_FG = new Color(0xB9, 0x1C, 0x1C);
    private static final Color ALT_ROW_BG = new Color(0xF8, 0xFA, 0xFC);

    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column
    ) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        setToolTipText(null);

        int modelRow = table.convertRowIndexToModel(row);
        int modelCol = table.convertColumnIndexToModel(column);
        LeadTableModel model = (LeadTableModel) table.getModel();
        Lead lead = model.getLeadAt(modelRow);

        if (modelCol == LeadTableModel.COL_ID) {
            setHorizontalAlignment(SwingConstants.CENTER);
        } else {
            setHorizontalAlignment(SwingConstants.LEFT);
        }

        if (isSelected) {
            setBackground(table.getSelectionBackground());
            setForeground(table.getSelectionForeground());
            setFont(table.getFont().deriveFont(modelCol == LeadTableModel.COL_STATUS ? Font.BOLD : Font.PLAIN));
            return this;
        }

        Color defaultBg = (row % 2 == 0) ? Color.WHITE : ALT_ROW_BG;
        setBackground(defaultBg);
        setForeground(new Color(0x1E, 0x29, 0x3B));
        setFont(table.getFont().deriveFont(Font.PLAIN));

        if (lead == null) {
            return this;
        }

        // Pewarnaan status pipeline
        if (modelCol == LeadTableModel.COL_STATUS && lead.getStatus() != null) {
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(table.getFont().deriveFont(Font.BOLD));
            switch (lead.getStatus()) {
                case NEW_LEAD -> {
                    setBackground(new Color(0xF1, 0xF5, 0xF9));
                    setForeground(new Color(0x33, 0x41, 0x55));
                }
                case CONTACTED -> {
                    setBackground(new Color(0xDB, 0xEA, 0xFE));
                    setForeground(new Color(0x1E, 0x40, 0xAF));
                }
                case SITE_SURVEY -> {
                    setBackground(new Color(0xFE, 0xF3, 0xC7));
                    setForeground(new Color(0x92, 0x40, 0x0E));
                }
                case QUOTATION -> {
                    setBackground(new Color(0xED, 0xE9, 0xFE));
                    setForeground(new Color(0x5B, 0x21, 0xB6));
                }
                case WON -> {
                    setBackground(new Color(0xD1, 0xFA, 0xE5));
                    setForeground(new Color(0x06, 0x5F, 0x46));
                }
                case LOST -> {
                    setBackground(new Color(0xFE, 0xE2, 0xE2));
                    setForeground(new Color(0x99, 0x1B, 0x1B));
                }
            }
            return this;
        }

        // Pengingat merah halus jika jadwal follow-up jatuh tempo / lewat khusus status aktif
        if (modelCol == LeadTableModel.COL_FOLLOWUP_DATE && isFollowupDueOrOverdue(lead, LocalDate.now())) {
            setBackground(OVERDUE_BG);
            setForeground(OVERDUE_FG);
            setFont(table.getFont().deriveFont(Font.BOLD));
            String rawDate = lead.getFollowupDate().trim();
            LocalDate due = LocalDate.parse(rawDate, STRICT_DATE);
            if (due.isEqual(LocalDate.now())) {
                setText(rawDate + " (Hari Ini)");
                setToolTipText("Jadwal follow-up jatuh tempo hari ini");
            } else {
                setText(rawDate + " (Lewat)");
                setToolTipText("Jadwal follow-up sudah lewat dari tanggal " + rawDate);
            }
        }

        return this;
    }

    /**
     * Mengembalikan {@code true} bila prospek masih aktif (bukan Won/Lost) dan
     * tanggal follow-up valid sudah tiba hari ini atau terlewat (BR-03).
     */
    public static boolean isFollowupDueOrOverdue(Lead lead, LocalDate referenceDate) {
        if (lead == null) {
            return false;
        }
        return isFollowupDueOrOverdue(lead.getStatus(), lead.getFollowupDate(), referenceDate);
    }

    /**
     * Memeriksa apakah jadwal follow-up jatuh tempo/terlewat berdasarkan status pipeline dan tanggal.
     */
    public static boolean isFollowupDueOrOverdue(LeadStatus status, String followupDate, LocalDate referenceDate) {
        if (status == null || status == LeadStatus.WON || status == LeadStatus.LOST) {
            return false;
        }
        if (followupDate == null || followupDate.isBlank()) {
            return false;
        }
        try {
            LocalDate dueDate = LocalDate.parse(followupDate.trim(), STRICT_DATE);
            return !dueDate.isAfter(referenceDate);
        } catch (DateTimeParseException ex) {
            return false;
        }
    }
}
