package com.teknotama.crm.ui;

import com.teknotama.crm.config.DatabaseManager;
import com.teknotama.crm.dao.FollowupLogDao;
import com.teknotama.crm.dao.LeadDao;
import com.teknotama.crm.dao.UserDao;
import com.teknotama.crm.model.FollowupLog;
import com.teknotama.crm.model.Lead;
import com.teknotama.crm.model.User;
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
import javax.swing.SwingWorker;
import javax.swing.table.TableColumnModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Jendela utama Milestone P10 v2.0 (Fitur 1: Tampil seluruh prospek B2B tersinkronisasi Supabase PostgreSQL).
 */
public class MainFrame extends JFrame {

    private final User currentUser;
    private final LeadDao leadDao;
    private final UserDao userDao;
    private final FollowupLogDao logDao;
    private final DatabaseManager databaseManager;
    private final Runnable onLogoutCallback;
    private final LeadValidator leadValidator = new LeadValidator();

    private final LeadTableModel tableModel = new LeadTableModel();
    private final JTable leadTable = new JTable(tableModel);
    private final JTextArea detailPreviewArea = new JTextArea(5, 40);
    private final JLabel statusBarLabel = new JLabel();
    private final JButton syncButton = new JButton("Sinkronkan");
    private final AtomicLong detailRequestSeq = new AtomicLong(0);

    public MainFrame(
            User currentUser,
            LeadDao leadDao,
            UserDao userDao,
            FollowupLogDao logDao,
            DatabaseManager databaseManager,
            Runnable onLogoutCallback
    ) {
        super("Teknotama CRM (TCRM) v2.0 — Daftar Prospek B2B Multi-User");
        this.currentUser = currentUser;
        this.leadDao = leadDao;
        this.userDao = userDao;
        this.logDao = logDao;
        this.databaseManager = databaseManager;
        this.onLogoutCallback = onLogoutCallback;

        initUi();
        syncFromCloud();
    }

    private void initUi() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 680));
        setPreferredSize(new Dimension(1280, 740));

        JPanel rootPanel = new JPanel(new BorderLayout(10, 10));
        rootPanel.setBorder(BorderFactory.createEmptyBorder(12, 14, 10, 14));
        setContentPane(rootPanel);

        JPanel topContainer = new JPanel(new BorderLayout(8, 8));

        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Daftar Prospek B2B & Jadwal Follow-Up — PT Teknotama Prakarsa Mulia");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 16f));
        JLabel subtitleLabel = new JLabel(
                "Sinkronisasi Supabase PostgreSQL | Urutan default: jadwal follow-up terdekat di atas"
        );
        subtitleLabel.setForeground(new Color(90, 102, 118));
        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);

        JPanel toolbarPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        String userDisplay = currentUser != null ? currentUser.getDisplayName() : "Tim Marketing";
        toolbarPanel.add(new JLabel("Pengguna: " + userDisplay));
        JButton addButton = new JButton("+ Tambah Prospek");
        addButton.setFont(addButton.getFont().deriveFont(Font.BOLD));
        addButton.addActionListener(e -> openAddDialog());
        syncButton.addActionListener(e -> syncFromCloud());
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> {
            dispose();
            if (onLogoutCallback != null) {
                onLogoutCallback.run();
            }
        });
        toolbarPanel.add(addButton);
        toolbarPanel.add(syncButton);
        toolbarPanel.add(logoutButton);

        topContainer.add(headerPanel, BorderLayout.WEST);
        topContainer.add(toolbarPanel, BorderLayout.EAST);
        rootPanel.add(topContainer, BorderLayout.NORTH);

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
        detailPanel.setBorder(BorderFactory.createTitledBorder("Detail Prospek, Kendala & Timeline Riwayat Follow-Up"));
        detailPanel.add(new JScrollPane(detailPreviewArea), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(leadTable),
                detailPanel
        );
        splitPane.setResizeWeight(0.72);
        splitPane.setOneTouchExpandable(true);
        rootPanel.add(splitPane, BorderLayout.CENTER);

        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 2));
        statusBarLabel.setForeground(new Color(71, 85, 105));
        statusPanel.add(statusBarLabel, BorderLayout.WEST);
        rootPanel.add(statusPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }

    private void configureColumnWidths() {
        TableColumnModel cm = leadTable.getColumnModel();
        cm.getColumn(LeadTableModel.COL_ID).setPreferredWidth(40);
        cm.getColumn(LeadTableModel.COL_ID).setMaxWidth(60);
        cm.getColumn(LeadTableModel.COL_COMPANY).setPreferredWidth(165);
        cm.getColumn(LeadTableModel.COL_PIC).setPreferredWidth(110);
        cm.getColumn(LeadTableModel.COL_CONTACT).setPreferredWidth(165);
        cm.getColumn(LeadTableModel.COL_LOCATION).setPreferredWidth(100);
        cm.getColumn(LeadTableModel.COL_CATEGORY).setPreferredWidth(155);
        cm.getColumn(LeadTableModel.COL_STATUS).setPreferredWidth(95);
        cm.getColumn(LeadTableModel.COL_FOLLOWUP_DATE).setPreferredWidth(115);
        cm.getColumn(LeadTableModel.COL_DOC_STATUS).setPreferredWidth(160);
        cm.getColumn(LeadTableModel.COL_BLOCKER).setPreferredWidth(140);
        cm.getColumn(LeadTableModel.COL_OWNER).setPreferredWidth(155);
    }

    private void updateDetailPreview() {
        int row = leadTable.getSelectedRow();
        long reqId = detailRequestSeq.incrementAndGet();
        if (row < 0) {
            detailPreviewArea.setText("Pilih satu prospek pada tabel untuk melihat detail dan riwayat follow-up.");
            return;
        }
        Lead lead = tableModel.getLeadAt(row);
        if (lead == null) {
            return;
        }
        String summary = "Perusahaan: " + safeText(lead.getCompanyName())
                + "  |  PIC Sales: " + safeText(lead.getAssignedToName()) + "\n"
                + "Kendala Kunjungan: " + safeText(lead.getBlockerReason())
                + "  |  Status Dokumentasi: " + (lead.getDocStatus() != null ? lead.getDocStatus().getLabel() : "-") + "\n"
                + "Kebutuhan BOQ: " + safeText(lead.getBoqSummary());
        detailPreviewArea.setText(summary + "\nTimeline Log Follow-Up: Memuat...");

        SwingWorker<List<FollowupLog>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<FollowupLog> doInBackground() throws Exception {
                return logDao.findByLeadId(lead.getId());
            }

            @Override
            protected void done() {
                if (reqId != detailRequestSeq.get()) {
                    return;
                }
                try {
                    List<FollowupLog> logs = get();
                    StringBuilder sb = new StringBuilder(summary).append("\nTimeline Log Follow-Up:\n");
                    if (logs.isEmpty()) {
                        sb.append(safeText(lead.getSalesNotes()));
                    } else {
                        for (FollowupLog log : logs) {
                            sb.append("• ").append(log.formatTimelineEntry()).append('\n');
                        }
                    }
                    detailPreviewArea.setText(sb.toString().trim());
                    detailPreviewArea.setCaretPosition(0);
                } catch (Exception ex) {
                    detailPreviewArea.setText(summary);
                }
            }
        };
        worker.execute();
    }

    private void openAddDialog() {
        syncButton.setEnabled(false);
        SwingWorker<List<User>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<User> doInBackground() throws Exception {
                return userDao.findAllUsers();
            }

            @Override
            protected void done() {
                syncButton.setEnabled(true);
                try {
                    List<User> users = get();
                    LeadFormDialog dialog = new LeadFormDialog(
                            MainFrame.this, currentUser, users, leadDao, logDao, leadValidator, null, List.of()
                    );
                    dialog.setVisible(true);
                    if (dialog.isSaved()) {
                        syncFromCloud();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            MainFrame.this,
                            "Gagal memuat daftar pengguna:\n" + ex.getMessage(),
                            "Kesalahan Basis Data",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };
        worker.execute();
    }

    public final void syncFromCloud() {
        syncButton.setEnabled(false);
        SwingWorker<List<Lead>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Lead> doInBackground() throws Exception {
                return leadDao.findAll();
            }

            @Override
            protected void done() {
                syncButton.setEnabled(true);
                try {
                    List<Lead> leads = get();
                    tableModel.setLeads(leads);
                    updateDetailPreview();
                    statusBarLabel.setText("Menampilkan " + leads.size() + " prospek B2B | Cloud DB: " + databaseManager.getDisplayTarget());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(
                            MainFrame.this,
                            "Gagal memuat prospek dari Supabase Cloud:\n" + cause.getMessage(),
                            "Kesalahan Basis Data",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };
        worker.execute();
    }

    private static String safeText(String value) {
        return (value == null || value.isBlank()) ? "-" : value.trim();
    }
}
