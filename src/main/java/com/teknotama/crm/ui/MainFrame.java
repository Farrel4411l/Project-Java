package com.teknotama.crm.ui;

import com.teknotama.crm.config.DatabaseManager;
import com.teknotama.crm.dao.LeadDao;
import com.teknotama.crm.model.Lead;
import com.teknotama.crm.service.LeadValidator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.TableColumnModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.util.List;

/**
 * Jendela utama aplikasi pencatatan prospek B2B PT Teknotama Prakarsa Mulia.
 * Menggunakan Layout Manager ({@link BorderLayout}, {@link FlowLayout}, {@link JSplitPane})
 * agar konsisten di Windows dan macOS.
 */
public class MainFrame extends JFrame {

    private final LeadDao leadDao;
    private final DatabaseManager databaseManager;
    private final LeadValidator leadValidator;
    private final LeadTableModel tableModel;
    private final JTable leadTable;
    private final JTextArea detailPreviewArea;
    private final JLabel statusBarLabel;

    public MainFrame(LeadDao leadDao, DatabaseManager databaseManager) {
        super("Teknotama CRM (TCRM) — Pencatatan Prospek B2B & Jadwal Follow-Up");
        this.leadDao = leadDao;
        this.databaseManager = databaseManager;
        this.leadValidator = new LeadValidator();
        this.tableModel = new LeadTableModel();
        this.leadTable = new JTable(tableModel);
        this.detailPreviewArea = new JTextArea(5, 40);
        this.statusBarLabel = new JLabel();

        initUi();
        reloadLeads();
    }

    private void initUi() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1080, 660));
        setPreferredSize(new Dimension(1260, 740));
        setLayout(new BorderLayout(10, 10));

        JPanel rootPanel = new JPanel(new BorderLayout(10, 10));
        rootPanel.setBorder(BorderFactory.createEmptyBorder(12, 14, 10, 14));
        setContentPane(rootPanel);

        // NORTH: Header + Toolbar
        JPanel topContainer = new JPanel(new BorderLayout(8, 8));

        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Daftar Prospek B2B & Jadwal Follow-Up — PT Teknotama Prakarsa Mulia");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 16f));
        JLabel subtitleLabel = new JLabel(
                "Pengguna: Pak Bram Bravo (Marketing) | Diurutkan dari jadwal follow-up terdekat"
        );
        subtitleLabel.setForeground(new Color(90, 102, 118));
        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);

        JPanel toolbarPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton addButton = new JButton("+ Tambah Prospek");
        addButton.setFont(addButton.getFont().deriveFont(Font.BOLD));
        addButton.addActionListener(e -> openAddDialog());

        JButton refreshButton = new JButton("Muat Ulang");
        refreshButton.addActionListener(e -> reloadLeads());

        toolbarPanel.add(addButton);
        toolbarPanel.add(refreshButton);

        topContainer.add(headerPanel, BorderLayout.WEST);
        topContainer.add(toolbarPanel, BorderLayout.EAST);
        rootPanel.add(topContainer, BorderLayout.NORTH);

        // CENTER: JTable + Panel Detail Riwayat Komunikasi & Kendala
        leadTable.setRowHeight(28);
        leadTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        leadTable.setFillsViewportHeight(true);
        leadTable.getTableHeader().setReorderingAllowed(false);
        configureColumnWidths();

        leadTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateDetailPreview();
            }
        });

        detailPreviewArea.setEditable(false);
        detailPreviewArea.setLineWrap(true);
        detailPreviewArea.setWrapStyleWord(true);
        detailPreviewArea.setBackground(new Color(0xF8, 0xFA, 0xFC));
        detailPreviewArea.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        JPanel detailPanel = new JPanel(new BorderLayout());
        detailPanel.setBorder(BorderFactory.createTitledBorder("Detail Prospek, Kendala & Riwayat Follow-Up Terakhir"));
        detailPanel.add(new JScrollPane(detailPreviewArea), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(leadTable),
                detailPanel
        );
        splitPane.setResizeWeight(0.72);
        splitPane.setOneTouchExpandable(true);
        rootPanel.add(splitPane, BorderLayout.CENTER);

        // SOUTH: Status bar
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 2));
        statusBarLabel.setForeground(new Color(71, 85, 105));
        statusPanel.add(statusBarLabel, BorderLayout.WEST);
        rootPanel.add(statusPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }

    private void openAddDialog() {
        LeadFormDialog dialog = new LeadFormDialog(this, leadDao, leadValidator);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            reloadLeads();
        }
    }

    private void updateDetailPreview() {
        int row = leadTable.getSelectedRow();
        if (row < 0) {
            detailPreviewArea.setText("Pilih satu prospek pada tabel untuk melihat kebutuhan BOQ, kendala kunjungan, "
                    + "status dokumentasi penagihan, dan riwayat follow-up terakhir.");
            return;
        }
        Lead lead = tableModel.getLeadAt(row);
        if (lead == null) {
            detailPreviewArea.setText("");
            return;
        }
        detailPreviewArea.setText(
                "Perusahaan: " + safeText(lead.getCompanyName()) + "  |  PIC: " + safeText(lead.getPicName()) + "\n"
                        + "Kendala Kunjungan: " + safeText(lead.getBlockerReason())
                        + "  |  Status Dokumentasi Penagihan: " + (lead.getDocStatus() != null ? lead.getDocStatus().getLabel() : "-") + "\n"
                        + "Kebutuhan BOQ: " + safeText(lead.getBoqSummary()) + "\n"
                        + "Riwayat Follow-Up:\n" + safeText(lead.getSalesNotes())
        );
        detailPreviewArea.setCaretPosition(0);
    }

    private static String safeText(String value) {
        return (value == null || value.isBlank()) ? "-" : value.trim();
    }

    private void configureColumnWidths() {
        TableColumnModel cm = leadTable.getColumnModel();
        cm.getColumn(LeadTableModel.COL_ID).setPreferredWidth(42);
        cm.getColumn(LeadTableModel.COL_ID).setMaxWidth(65);
        cm.getColumn(LeadTableModel.COL_COMPANY).setPreferredWidth(175);
        cm.getColumn(LeadTableModel.COL_PIC).setPreferredWidth(115);
        cm.getColumn(LeadTableModel.COL_CONTACT).setPreferredWidth(170);
        cm.getColumn(LeadTableModel.COL_LOCATION).setPreferredWidth(105);
        cm.getColumn(LeadTableModel.COL_CATEGORY).setPreferredWidth(160);
        cm.getColumn(LeadTableModel.COL_STATUS).setPreferredWidth(95);
        cm.getColumn(LeadTableModel.COL_FOLLOWUP_DATE).setPreferredWidth(115);
        cm.getColumn(LeadTableModel.COL_DOC_STATUS).setPreferredWidth(165);
        cm.getColumn(LeadTableModel.COL_BLOCKER).setPreferredWidth(155);
    }

    public final void reloadLeads() {
        try {
            List<Lead> leads = leadDao.findAll();
            tableModel.setLeads(leads);
            updateDetailPreview();
            String dbLocation = databaseManager.getDbPath().toString();
            if (leads.isEmpty()) {
                statusBarLabel.setText("Belum ada data prospek tersimpan | Basis data: " + dbLocation);
            } else {
                statusBarLabel.setText("Menampilkan " + leads.size() + " prospek B2B | Basis data: " + dbLocation);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat daftar prospek dari basis data:\n" + ex.getMessage(),
                    "Kesalahan Basis Data",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
