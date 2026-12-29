package com.teknotama.crm.ui;

import com.teknotama.crm.config.DatabaseManager;
import com.teknotama.crm.dao.AttachmentDao;
import com.teknotama.crm.dao.FollowupLogDao;
import com.teknotama.crm.dao.LeadDao;
import com.teknotama.crm.dao.UserDao;
import com.teknotama.crm.model.FollowupLog;
import com.teknotama.crm.model.Lead;
import com.teknotama.crm.model.LeadAttachment;
import com.teknotama.crm.model.LeadStatus;
import com.teknotama.crm.model.User;
import com.teknotama.crm.service.CsvExporter;
import com.teknotama.crm.service.GeminiAiService;
import com.teknotama.crm.service.LeadValidator;
import com.teknotama.crm.service.SupabaseStorageService;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * <h2>Jendela Utama Aplikasi Teknotama B2B CRM (TCRM) Versi 2.1</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 1 — Main Presentation Frame ({@code com.teknotama.crm.ui}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-001} s.d. {@code UR.TCRM.01-010}, {@code NFR.TCRM.01-002}, {@code NFR.TCRM.01-003}.</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-003}, {@code 004}, {@code 010}, {@code 013}, {@code 016..025};
 *         mencakup alur seluruh Use Case {@code UC-01} s.d. {@code UC-09} termasuk Two-Tier Photo Evidence ({@code AttachmentDialog}).</li>
 *     <li><b>Traceability SDD:</b> Section 5.2.1 ({@code MainFrame}), Section 6.1.2 (Anti-Orphan Cleanup), Section 7.1–7.3.</li>
 *     <li><b>Sintaks &amp; Konsep Java Swing Kunci:</b>
 *         <ul>
 *             <li>Hierarki Layout Manager ({@link BorderLayout}, {@link BoxLayout}, {@link GridLayout}, {@link FlowLayout},
 *                 {@link JSplitPane}) sehingga tampilan responsif lintas OS dan bebas absolute positioning.</li>
 *             <li>{@link TableRowSorter} mengaktifkan sort naik/turun seluruh kolom dengan komparator tanggal kustom (nilai kosong {@code "-"} di akhir).</li>
 *             <li>{@link DocumentListener} + {@code javax.swing.Timer} debounce 250 ms agar kueri {@code ILIKE} tidak membanjiri Supabase tiap ketikan huruf.</li>
 *             <li>Auto-polling {@code syncTimer} 30 detik memakai penjaga thread-safe {@link AtomicBoolean} ({@code compareAndSet}) dan flag {@code modalOpen}.</li>
 *             <li>{@link AtomicLong} ({@code detailRequestSeq}) mencegah race condition tampilan log saat pengguna berpindah baris cepat.</li>
 *             <li>{@link WindowAdapter#windowClosed} menghentikan kedua timer secara bersih saat jendela ditutup atau logout.</li>
 *         </ul>
 *     </li>
 * </ul>
 */
public class MainFrame extends JFrame {

    private static final String ALL_STATUS_OPTION = "Semua Status";
    private static final int AUTO_SYNC_INTERVAL_MS = 30_000;
    private static final int SEARCH_DEBOUNCE_MS = 250;
    private static final DateTimeFormatter CLOCK_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final User currentUser;
    private final LeadDao leadDao;
    private final UserDao userDao;
    private final FollowupLogDao logDao;
    private final AttachmentDao attachmentDao;
    private final GeminiAiService aiService;
    private final SupabaseStorageService storageService;
    private final DatabaseManager databaseManager;
    private final Runnable onLogoutCallback;

    private final LeadValidator leadValidator;
    private final CsvExporter csvExporter;
    private final LeadTableModel tableModel;
    private final JTable leadTable;
    private final TableRowSorter<LeadTableModel> tableSorter;

    private final JLabel kpiTotalValue = new JLabel("0");
    private final JLabel kpiSurveyValue = new JLabel("0");
    private final JLabel kpiWonValue = new JLabel("0");
    private final JLabel kpiOverdueValue = new JLabel("0");

    private final JTextField searchField = new JTextField(14);
    private final JComboBox<Object> statusFilterCombo = new JComboBox<>();
    private final JTextArea detailPreviewArea = new JTextArea(6, 40);
    private final JLabel statusBarLabel = new JLabel();
    private final JLabel syncIndicatorLabel = new JLabel("Siap");
    private final JButton syncButton = new JButton("Sinkronkan");

    // Penjaga konkurensi: mencegah polling ganda tumpang tindih atau memblokir dialog modal.
    private final AtomicBoolean syncInProgress = new AtomicBoolean(false);
    private final AtomicBoolean pendingManualSync = new AtomicBoolean(false);
    private final AtomicBoolean modalOpen = new AtomicBoolean(false);
    private boolean suppressingSelectionEvents = false;
    // Nomor urut permintaan detail: mengabaikan hasil SwingWorker lama jika user sudah mengklik baris lain.
    private final AtomicLong detailRequestSeq = new AtomicLong(0);

    private final Timer syncTimer;
    private final Timer searchDebounceTimer;

    public MainFrame(
            User currentUser,
            LeadDao leadDao,
            UserDao userDao,
            FollowupLogDao logDao,
            AttachmentDao attachmentDao,
            GeminiAiService aiService,
            SupabaseStorageService storageService,
            DatabaseManager databaseManager,
            Runnable onLogoutCallback
    ) {
        super("Teknotama CRM (TCRM) v2.1 — Two-Tier Supabase & Gemini AI");
        this.currentUser = currentUser;
        this.leadDao = leadDao;
        this.userDao = userDao;
        this.logDao = logDao;
        this.attachmentDao = attachmentDao;
        this.aiService = aiService;
        this.storageService = storageService;
        this.databaseManager = databaseManager;
        this.onLogoutCallback = onLogoutCallback;

        this.leadValidator = new LeadValidator();
        this.csvExporter = new CsvExporter();
        this.tableModel = new LeadTableModel();
        this.leadTable = new JTable(tableModel);
        this.tableSorter = new TableRowSorter<>(tableModel);

        ensureIndonesianOptionPaneButtons();
        initUi();

        // Timer sekali jalan (setRepeats = false) menunda panggilan search 250 ms setelah user berhenti mengetik.
        this.searchDebounceTimer = new Timer(SEARCH_DEBOUNCE_MS, e -> syncFromCloud(false));
        this.searchDebounceTimer.setRepeats(false);

        // Auto-sync latar setiap 30 detik agar pembaruan Pengguna A otomatis tampil di Pengguna B (SRS.TCRM.01-003).
        this.syncTimer = new Timer(AUTO_SYNC_INTERVAL_MS, e -> {
            if (!syncInProgress.get() && !modalOpen.get()) {
                syncFromCloud(true);
            }
        });
        this.syncTimer.setRepeats(true);
        this.syncTimer.start();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                stopTimers();
            }
        });

        syncFromCloud(false);
    }

    private void ensureIndonesianOptionPaneButtons() {
        UIManager.put("OptionPane.yesButtonText", "Ya");
        UIManager.put("OptionPane.noButtonText", "Tidak");
        UIManager.put("OptionPane.cancelButtonText", "Batal");
        UIManager.put("OptionPane.okButtonText", "OK");
    }

    private void stopTimers() {
        if (syncTimer != null) {
            syncTimer.stop();
        }
        if (searchDebounceTimer != null) {
            searchDebounceTimer.stop();
        }
    }

    private void initUi() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 700));
        setPreferredSize(new Dimension(1340, 780));

        JPanel rootPanel = new JPanel(new BorderLayout(10, 10));
        rootPanel.setBorder(BorderFactory.createEmptyBorder(12, 14, 10, 14));
        setContentPane(rootPanel);

        // NORTH: Header + Bilah Sesi User + 4 Kartu KPI + Toolbar
        JPanel northContainer = new JPanel();
        northContainer.setLayout(new BoxLayout(northContainer, BoxLayout.Y_AXIS));

        JPanel headerPanel = new JPanel(new BorderLayout(10, 0));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        JPanel titleBox = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Pencatatan Prospek B2B & Jadwal Follow-Up — PT Teknotama Prakarsa Mulia");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 17f));
        JLabel subtitleLabel = new JLabel(
                "Arsitektur v2.1: Sinkronisasi Multi-User Two-Tier Supabase (PostgreSQL + Object Storage) + 2 Fitur Gemini AI"
        );
        subtitleLabel.setForeground(new Color(90, 102, 118));
        titleBox.add(titleLabel, BorderLayout.NORTH);
        titleBox.add(subtitleLabel, BorderLayout.SOUTH);

        JPanel sessionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        String userDisplay = currentUser != null ? currentUser.getDisplayName() + " (" + currentUser.getRole() + ")" : "Tim Marketing";
        JLabel userSessionLabel = new JLabel("Pengguna Aktif: " + userDisplay);
        userSessionLabel.setFont(userSessionLabel.getFont().deriveFont(Font.BOLD, 12.5f));
        userSessionLabel.setForeground(new Color(0x1E, 0x3A, 0x8A));

        syncButton.addActionListener(e -> syncFromCloud(false));
        JButton logoutButton = new JButton("Ganti Pengguna / Logout");
        logoutButton.addActionListener(e -> performLogout());

        sessionPanel.add(userSessionLabel);
        sessionPanel.add(syncButton);
        sessionPanel.add(logoutButton);

        headerPanel.add(titleBox, BorderLayout.WEST);
        headerPanel.add(sessionPanel, BorderLayout.EAST);

        JPanel kpiPanel = buildKpiPanel();
        JPanel toolbarPanel = buildToolbarPanel();

        northContainer.add(headerPanel);
        northContainer.add(kpiPanel);
        northContainer.add(toolbarPanel);
        rootPanel.add(northContainer, BorderLayout.NORTH);

        // CENTER: JTable + JSplitPane Detail Prospek & Timeline Multi-User
        leadTable.setRowHeight(30);
        leadTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        leadTable.setFillsViewportHeight(true);
        leadTable.getTableHeader().setReorderingAllowed(false);

        configureTableSorter();
        leadTable.setRowSorter(tableSorter);
        leadTable.setDefaultRenderer(Object.class, new StatusCellRenderer());
        leadTable.setDefaultRenderer(String.class, new StatusCellRenderer());
        leadTable.setDefaultRenderer(Long.class, new StatusCellRenderer());
        configureColumnWidths();

        leadTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !suppressingSelectionEvents) {
                updateDetailPreview();
            }
        });

        // Klik ganda 2x pada baris langsung membuka dialog Ubah (UC-03).
        leadTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && leadTable.getSelectedRow() >= 0) {
                    openEditDialog();
                }
            }
        });

        detailPreviewArea.setEditable(false);
        detailPreviewArea.setLineWrap(true);
        detailPreviewArea.setWrapStyleWord(true);
        detailPreviewArea.setBackground(new Color(0xF8, 0xFA, 0xFC));
        detailPreviewArea.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        JPanel detailPanel = new JPanel(new BorderLayout());
        detailPanel.setBorder(BorderFactory.createTitledBorder("Detail Prospek, Jejak Audit User, Kendala & Timeline Riwayat Follow-Up"));
        detailPanel.add(new JScrollPane(detailPreviewArea), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(leadTable),
                detailPanel
        );
        splitPane.setResizeWeight(0.71);
        splitPane.setOneTouchExpandable(true);
        rootPanel.add(splitPane, BorderLayout.CENTER);

        // SOUTH: Status Bar + Status Sinkronisasi
        JPanel statusPanel = new JPanel(new BorderLayout(10, 0));
        statusPanel.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 2));
        statusBarLabel.setForeground(new Color(71, 85, 105));
        syncIndicatorLabel.setForeground(new Color(0x05, 0x96, 0x69));
        statusPanel.add(statusBarLabel, BorderLayout.WEST);
        statusPanel.add(syncIndicatorLabel, BorderLayout.EAST);
        rootPanel.add(statusPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buildKpiPanel() {
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 12, 0));
        kpiGrid.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        kpiGrid.add(createKpiCard("Total Prospek", kpiTotalValue, new Color(0xEF, 0xF6, 0xFF), new Color(0x1D, 0x4E, 0xD8)));
        kpiGrid.add(createKpiCard("Tahap Site Survey", kpiSurveyValue, new Color(0xFF, 0xFB, 0xEB), new Color(0xD9, 0x77, 0x06)));
        kpiGrid.add(createKpiCard("Prospek Won", kpiWonValue, new Color(0xEC, 0xFD, 0xF5), new Color(0x05, 0x96, 0x69)));
        kpiGrid.add(createKpiCard("Jatuh Tempo Follow-Up", kpiOverdueValue, new Color(0xFE, 0xF2, 0xF2), new Color(0xDC, 0x26, 0x26)));

        return kpiGrid;
    }

    private JPanel createKpiCard(String labelText, JLabel valueLabel, Color bgColor, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBackground(bgColor);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accentColor, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        JLabel title = new JLabel(labelText);
        title.setForeground(new Color(0x33, 0x41, 0x55));
        title.setFont(title.getFont().deriveFont(Font.PLAIN, 12f));

        valueLabel.setForeground(accentColor);
        valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, 22f));

        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildToolbarPanel() {
        JPanel toolbar = new JPanel(new BorderLayout(8, 6));
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchField.setToolTipText("Cari berdasarkan Nama Perusahaan, Nama PIC, atau Lokasi Proyek");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applySearchAndFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applySearchAndFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applySearchAndFilter();
            }
        });

        statusFilterCombo.addItem(ALL_STATUS_OPTION);
        for (LeadStatus status : LeadStatus.values()) {
            statusFilterCombo.addItem(status);
        }
        statusFilterCombo.addActionListener(e -> syncFromCloud(false));

        JButton resetButton = new JButton("Reset");
        resetButton.addActionListener(e -> {
            searchField.setText("");
            statusFilterCombo.setSelectedIndex(0);
            syncFromCloud(false);
        });

        filterPanel.add(new JLabel("Cari:"));
        filterPanel.add(searchField);
        filterPanel.add(new JLabel("Status:"));
        filterPanel.add(statusFilterCombo);
        filterPanel.add(resetButton);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        JButton addButton = new JButton("+ Tambah Prospek");
        addButton.setFont(addButton.getFont().deriveFont(Font.BOLD));
        addButton.addActionListener(e -> openAddDialog());

        JButton editButton = new JButton("Ubah");
        editButton.addActionListener(e -> openEditDialog());

        JButton deleteButton = new JButton("Hapus");
        deleteButton.addActionListener(e -> deleteSelectedLead());

        JButton photoButton = new JButton("Foto Bukti");
        photoButton.addActionListener(e -> openAttachmentDialog());

        JButton aiFollowupButton = new JButton("Bantu Follow-Up (AI)");
        aiFollowupButton.setFont(aiFollowupButton.getFont().deriveFont(Font.BOLD));
        aiFollowupButton.addActionListener(e -> openAiFollowupAssistant());

        JButton evalButton = new JButton("Evaluasi Closing");
        evalButton.addActionListener(e -> openEvaluationDialog());

        JButton exportButton = new JButton("Ekspor CSV");
        exportButton.addActionListener(e -> exportCsv());

        actionPanel.add(addButton);
        actionPanel.add(editButton);
        actionPanel.add(deleteButton);
        actionPanel.add(photoButton);
        actionPanel.add(aiFollowupButton);
        actionPanel.add(evalButton);
        actionPanel.add(exportButton);

        toolbar.add(filterPanel, BorderLayout.WEST);
        toolbar.add(actionPanel, BorderLayout.EAST);
        return toolbar;
    }

    private void configureTableSorter() {
        // Komparator tanggal kustom: prospek tanpa tanggal ("-" / kosong) digeser ke urutan paling bawah ("9999-99-99")
        // saat user mengklik kolom Jadwal Follow-Up untuk diurutkan menaik (SRS.TCRM.01-022).
        tableSorter.setComparator(LeadTableModel.COL_FOLLOWUP_DATE, Comparator.comparing(val -> {
            String s = val == null ? "" : val.toString().trim();
            return (s.isEmpty() || "-".equals(s)) ? "9999-99-99" : s;
        }));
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
        cm.getColumn(LeadTableModel.COL_FOLLOWUP_DATE).setPreferredWidth(130);
        cm.getColumn(LeadTableModel.COL_DOC_STATUS).setPreferredWidth(160);
        cm.getColumn(LeadTableModel.COL_BLOCKER).setPreferredWidth(140);
        cm.getColumn(LeadTableModel.COL_OWNER).setPreferredWidth(155);
    }

    private void applySearchAndFilter() {
        // Debounce 250 ms: me-restart timer setiap ketikan baru sehingga kueri ILIKE ke Supabase
        // hanya dikirim sekali ketika pengguna berhenti mengetik selama 0,25 detik (hemat bandwidth & koneksi pooler).
        searchDebounceTimer.restart();
    }

    private void updateDetailPreview() {
        Lead lead = getSelectedLead();
        // AtomicLong menaikkan nomor urut request; bila user klik baris A lalu cepat klik baris B,
        // hasil muat log baris A yang selesai belakangan akan mendeteksi nomornya sudah usang dan otomatis diabaikan.
        long reqId = detailRequestSeq.incrementAndGet();
        if (lead == null) {
            detailPreviewArea.setText("Pilih satu prospek pada tabel untuk melihat kebutuhan BOQ, kendala kunjungan, "
                    + "status dokumentasi penagihan, penanggung jawab, serta timeline riwayat follow-up lintas pengguna.");
            return;
        }

        String headerSummary = buildDetailHeader(lead);
        detailPreviewArea.setText(headerSummary + "\nTimeline Log Follow-Up (Multi-User): Memuat...");
        detailPreviewArea.setCaretPosition(0);

        if (logDao == null || lead.getId() <= 0) {
            return;
        }

        SwingWorker<List<FollowupLog>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<FollowupLog> doInBackground() throws Exception {
                return logDao.findByLeadId(lead.getId());
            }

            @Override
            protected void done() {
                // Buang hasil kueri apabila user sudah berpindah ke baris lain (cegah race condition tampilan).
                if (reqId != detailRequestSeq.get()) {
                    return;
                }
                try {
                    List<FollowupLog> logs = get();
                    StringBuilder timeline = new StringBuilder();
                    if (logs != null && !logs.isEmpty()) {
                        for (FollowupLog log : logs) {
                            timeline.append("• ").append(log.formatTimelineEntry()).append('\n');
                        }
                    } else if (lead.getSalesNotes() != null && !lead.getSalesNotes().isBlank()) {
                        timeline.append(lead.getSalesNotes().trim());
                    } else {
                        timeline.append("-");
                    }
                    detailPreviewArea.setText(headerSummary + "\nTimeline Log Follow-Up (Multi-User):\n" + timeline.toString().trim());
                    detailPreviewArea.setCaretPosition(0);
                } catch (Exception ex) {
                    detailPreviewArea.setText(headerSummary + "\nRingkasan Catatan:\n" + safeText(lead.getSalesNotes()));
                }
            }
        };
        worker.execute();
    }

    private String buildDetailHeader(Lead lead) {
        return "Perusahaan: " + safeText(lead.getCompanyName())
                + "  |  PIC Klien: " + safeText(lead.getPicName())
                + "  |  PIC Sales: " + safeText(lead.getAssignedToName())
                + "  |  Diperbarui Oleh: " + safeText(lead.getUpdatedByName()) + "\n"
                + "Kendala Kunjungan: " + safeText(lead.getBlockerReason())
                + "  |  Status Dokumentasi Penagihan: " + (lead.getDocStatus() != null ? lead.getDocStatus().getLabel() : "-") + "\n"
                + "Kebutuhan BOQ: " + safeText(lead.getBoqSummary());
    }

    private Lead getSelectedLead() {
        int viewRow = leadTable.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = leadTable.convertRowIndexToModel(viewRow);
        return tableModel.getLeadAt(modelRow);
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
                    modalOpen.set(true);
                    try {
                        dialog.setVisible(true);
                    } finally {
                        modalOpen.set(false);
                    }
                    if (dialog.isSaved()) {
                        syncFromCloud(false);
                    }
                } catch (Exception ex) {
                    showDbError("Gagal memuat daftar pengguna dari Supabase Cloud", ex);
                }
            }
        };
        worker.execute();
    }

    private void openEditDialog() {
        Lead selected = getSelectedLead();
        if (selected == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih satu baris prospek pada tabel terlebih dahulu untuk diubah.",
                    "Tidak Ada Baris Dipilih",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        syncButton.setEnabled(false);
        SwingWorker<EditFormData, Void> worker = new SwingWorker<>() {
            @Override
            protected EditFormData doInBackground() throws Exception {
                List<User> users = userDao.findAllUsers();
                List<FollowupLog> logs = logDao.findByLeadId(selected.getId());
                return new EditFormData(users, logs);
            }

            @Override
            protected void done() {
                syncButton.setEnabled(true);
                try {
                    EditFormData data = get();
                    LeadFormDialog dialog = new LeadFormDialog(
                            MainFrame.this,
                            currentUser,
                            data.users(),
                            leadDao,
                            logDao,
                            leadValidator,
                            selected,
                            data.logs()
                    );
                    modalOpen.set(true);
                    try {
                        dialog.setVisible(true);
                    } finally {
                        modalOpen.set(false);
                    }
                    if (dialog.isSaved()) {
                        syncFromCloud(false);
                    }
                } catch (Exception ex) {
                    showDbError("Gagal memuat rincian prospek dari Supabase Cloud", ex);
                }
            }
        };
        worker.execute();
    }

    private void openAttachmentDialog() {
        Lead selected = getSelectedLead();
        if (selected == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih satu baris prospek pada tabel terlebih dahulu untuk mengelola Foto Bukti.",
                    "Tidak Ada Baris Dipilih",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        if (attachmentDao == null || storageService == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Layanan penyimpanan Foto Bukti belum terhubung.",
                    "Layanan Tidak Tersedia",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        AttachmentDialog dialog = new AttachmentDialog(this, selected, currentUser, attachmentDao, storageService);
        modalOpen.set(true);
        try {
            dialog.setVisible(true);
        } finally {
            modalOpen.set(false);
        }
    }

    private void openAiFollowupAssistant() {
        Lead selected = getSelectedLead();
        if (selected == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih satu baris prospek pada tabel terlebih dahulu untuk menjalankan Bantu Follow-Up (AI).",
                    "Tidak Ada Baris Dipilih",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        AiAssistantDialog dialog = new AiAssistantDialog(this, selected, logDao, aiService);
        modalOpen.set(true);
        try {
            dialog.setVisible(true);
        } finally {
            modalOpen.set(false);
        }
    }

    private void openEvaluationDialog() {
        syncIndicatorLabel.setText("Memuat data evaluasi...");
        SwingWorker<List<Lead>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Lead> doInBackground() throws Exception {
                return leadDao.findAll();
            }

            @Override
            protected void done() {
                syncIndicatorLabel.setText("Siap");
                try {
                    List<Lead> allLeads = get();
                    ClosingEvaluationDialog dialog = new ClosingEvaluationDialog(MainFrame.this, allLeads, aiService);
                    modalOpen.set(true);
                    try {
                        dialog.setVisible(true);
                    } finally {
                        modalOpen.set(false);
                    }
                } catch (Exception ex) {
                    showDbError("Gagal memuat data untuk evaluasi closing", ex);
                }
            }
        };
        worker.execute();
    }

    private void deleteSelectedLead() {
        Lead selected = getSelectedLead();
        if (selected == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih satu baris prospek pada tabel terlebih dahulu untuk dihapus.",
                    "Tidak Ada Baris Dipilih",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        int choice;
        modalOpen.set(true);
        try {
            choice = JOptionPane.showConfirmDialog(
                    this,
                    "Apakah Anda yakin ingin menghapus data prospek:\n\"" + selected.getCompanyName() + "\"?\n"
                            + "Seluruh riwayat follow-up dan foto bukti terkait juga akan dihapus. Tindakan ini tidak dapat dibatalkan.",
                    "Konfirmasi Hapus Prospek",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
        } finally {
            modalOpen.set(false);
        }

        if (choice == JOptionPane.YES_OPTION) {
            syncIndicatorLabel.setText("Menghapus prospek & membersihkan storage...");
            SwingWorker<DeleteLeadOutcome, Void> worker = new SwingWorker<>() {
                @Override
                protected DeleteLeadOutcome doInBackground() throws Exception {
                    return deleteLeadWithCleanup(selected.getId(), leadDao, attachmentDao, storageService);
                }

                @Override
                protected void done() {
                    try {
                        DeleteLeadOutcome outcome = get();
                        if (outcome.success()) {
                            syncFromCloud(false);
                        } else {
                            syncIndicatorLabel.setForeground(new Color(0xB9, 0x1C, 0x1C));
                            syncIndicatorLabel.setText("Penghapusan dibatalkan (anti-orphan)");
                            JOptionPane.showMessageDialog(
                                    MainFrame.this,
                                    outcome.message(),
                                    "Hapus Prospek Dibatalkan (Anti-Orphan)",
                                    JOptionPane.WARNING_MESSAGE
                            );
                        }
                    } catch (Exception ex) {
                        showDbError("Gagal menghapus prospek dari basis data", ex);
                    }
                }
            };
            worker.execute();
        }
    }

    /**
     * Menghapus seluruh objek lampiran prospek di Supabase Storage terlebih dahulu dengan prinsip <i>fail-closed</i>
     * (SDD Sec. 6.1.2 &amp; {@code SRS.TCRM.01-010}): jika satu objek gagal dihapus dari bucket atau Storage belum
     * terkonfigurasi saat prospek masih memiliki foto bukti, penghapusan baris {@code leads} dibatalkan guna mencegah <i>orphan file</i>.
     */
    static DeleteLeadOutcome deleteLeadWithCleanup(
            long leadId,
            LeadDao leadDao,
            AttachmentDao attachmentDao,
            SupabaseStorageService storageService
    ) throws SQLException {
        if (attachmentDao != null) {
            List<LeadAttachment> attachments = attachmentDao.findByLeadId(leadId);
            if (!attachments.isEmpty()) {
                if (storageService == null || !storageService.isConfigured()) {
                    return new DeleteLeadOutcome(
                            false,
                            "Penghapusan prospek dibatalkan untuk mencegah orphan file di Supabase Storage.\n"
                                    + "Prospek ini masih memiliki " + attachments.size()
                                    + " foto bukti, namun konfigurasi supabase.url / supabase.key belum aktif pada config.properties."
                    );
                }
                for (LeadAttachment att : attachments) {
                    if (att.getStoragePath() != null && !att.getStoragePath().isBlank()) {
                        SupabaseStorageService.DeleteResult res = storageService.deleteObject(att.getStoragePath());
                        if (!res.success()) {
                            return new DeleteLeadOutcome(
                                    false,
                                    "Penghapusan prospek dibatalkan untuk mencegah orphan file di Supabase Storage.\n"
                                            + "Gagal menghapus objek foto \"" + safeText(att.getFileName()) + "\": " + res.message()
                            );
                        }
                    }
                }
            }
        }
        boolean deleted = leadDao.delete(leadId);
        return new DeleteLeadOutcome(
                deleted,
                deleted ? "Prospek berhasil dihapus bersih." : "Data prospek tidak ditemukan di basis data."
        );
    }

    private void exportCsv() {
        List<Lead> displayedLeads = tableModel.getLeads();
        if (displayedLeads.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Tidak ada data prospek yang dapat diekspor saat ini.",
                    "Data Kosong",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Daftar Prospek sebagai CSV (UTF-8 BOM)");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV (Comma Separated Values) (*.csv)", "csv"));
        chooser.setSelectedFile(new File("prospek_teknotama_" + LocalDate.now() + ".csv"));

        modalOpen.set(true);
        try {
            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }

            Path target = chooser.getSelectedFile().toPath();
            if (!target.getFileName().toString().toLowerCase().endsWith(".csv")) {
                target = target.resolveSibling(target.getFileName() + ".csv");
            }

            if (Files.exists(target)) {
                int overwrite = JOptionPane.showConfirmDialog(
                        this,
                        "Berkas \"" + target.getFileName() + "\" sudah ada. Timpa berkas yang ada?",
                        "Konfirmasi Timpa Berkas",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );
                if (overwrite != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            csvExporter.exportToCsv(displayedLeads, target);
            JOptionPane.showMessageDialog(
                    this,
                    "Berhasil mengekspor " + displayedLeads.size() + " prospek ke:\n" + target.toAbsolutePath(),
                    "Ekspor CSV Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mengekspor berkas CSV.\n"
                            + "Jika berkas target sedang dibuka di Microsoft Excel atau berada di folder read-only, "
                            + "tutup Excel atau pilih lokasi lain lalu coba lagi.\n\nDetail: " + ex.getMessage(),
                    "Kesalahan Ekspor CSV",
                    JOptionPane.ERROR_MESSAGE
            );
        } finally {
            modalOpen.set(false);
        }
    }

    /**
     * Memuat ulang seluruh data dan hasil pencarian/filter dari Supabase PostgreSQL melalui {@link SwingWorker}
     * tanpa memblokir Event Dispatch Thread Swing ({@code SRS.TCRM.01-003}).
     */
    public final void syncFromCloud(boolean backgroundPoll) {
        // compareAndSet(false, true) adalah kunci atomik bebas race-condition: hanya 1 thread sync yang boleh jalan.
        if (!syncInProgress.compareAndSet(false, true)) {
            // Jangan buang aksi pencarian/filter/tombol manual ketika auto-polling 30 detik sedang berjalan (F-03):
            // tandai pendingManualSync = true agar begitu polling selesai, pencarian terbaru user langsung dieksekusi!
            if (!backgroundPoll) {
                pendingManualSync.set(true);
            }
            return;
        }

        final String query = searchField.getText();
        final Object selectedStatus = statusFilterCombo.getSelectedItem();
        final LeadStatus statusFilter = (selectedStatus instanceof LeadStatus ls) ? ls : null;
        final Lead previouslySelected = getSelectedLead();
        final Long preservedId = previouslySelected != null ? previouslySelected.getId() : null;

        if (!backgroundPoll) {
            syncButton.setEnabled(false);
            syncIndicatorLabel.setForeground(new Color(0x1D, 0x4E, 0xD8));
            syncIndicatorLabel.setText("Menyinkronkan Supabase...");
        }

        SwingWorker<SyncResult, Void> worker = new SwingWorker<>() {
            @Override
            protected SyncResult doInBackground() throws Exception {
                // 1. Ambil daftar utuh untuk menghitung 4 Kartu KPI secara akurat (tidak terpengaruh filter pencarian).
                List<Lead> allLeads = leadDao.findAll();
                // 2. Jika tidak ada kata kunci pencarian maupun filter status, pakai daftar yang sama tanpa kueri kedua!
                List<Lead> visibleLeads = ((query == null || query.isBlank()) && statusFilter == null)
                        ? allLeads
                        : leadDao.searchAndFilter(query, statusFilter);
                return new SyncResult(allLeads, visibleLeads);
            }

            @Override
            protected void done() {
                syncInProgress.set(false);
                syncButton.setEnabled(true);
                try {
                    SyncResult result = get();
                    suppressingSelectionEvents = true;
                    try {
                        tableModel.setLeads(result.visibleLeads());
                        // Pulihkan baris yang sedang dipilih user tanpa memicu updateDetailPreview ganda.
                        restoreSelectionById(preservedId);
                    } finally {
                        suppressingSelectionEvents = false;
                    }
                    refreshKpiCards(result.allLeads());
                    updateDetailPreview();

                    statusBarLabel.setText(
                            "Menampilkan " + result.visibleLeads().size() + " dari " + result.allLeads().size()
                                    + " prospek B2B | Cloud DB: " + databaseManager.getDisplayTarget()
                    );
                    syncIndicatorLabel.setForeground(new Color(0x05, 0x96, 0x69));
                    syncIndicatorLabel.setText("Tersinkronisasi pukul " + LocalTime.now().format(CLOCK_FMT));
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    syncIndicatorLabel.setForeground(new Color(0xB9, 0x1C, 0x1C));
                    syncIndicatorLabel.setText("Sinkronisasi terganggu");
                    if (!backgroundPoll) {
                        showDbError("Gagal memuat daftar prospek dari Supabase Cloud", ex);
                    }
                }
                // Bila selama proses sync tadi user sempat mengetik pencarian/mengubah filter, jalankan ulang segera.
                if (pendingManualSync.getAndSet(false)) {
                    syncFromCloud(false);
                }
            }
        };
        worker.execute();
    }

    private void restoreSelectionById(Long leadId) {
        if (leadId == null || leadId <= 0) {
            return;
        }
        List<Lead> rows = tableModel.getLeads();
        for (int modelRow = 0; modelRow < rows.size(); modelRow++) {
            if (rows.get(modelRow).getId() == leadId) {
                int viewRow = leadTable.convertRowIndexToView(modelRow);
                if (viewRow >= 0) {
                    leadTable.setRowSelectionInterval(viewRow, viewRow);
                }
                break;
            }
        }
    }

    private void performLogout() {
        stopTimers();
        dispose();
        if (onLogoutCallback != null) {
            onLogoutCallback.run();
        }
    }

    private void refreshKpiCards(List<Lead> allLeads) {
        int total = allLeads.size();
        int siteSurvey = 0;
        int won = 0;
        int overdue = 0;
        LocalDate today = LocalDate.now();

        for (Lead lead : allLeads) {
            if (lead.getStatus() == LeadStatus.SITE_SURVEY) {
                siteSurvey++;
            } else if (lead.getStatus() == LeadStatus.WON) {
                won++;
            }
            if (StatusCellRenderer.isFollowupDueOrOverdue(lead, today)) {
                overdue++;
            }
        }

        kpiTotalValue.setText(String.valueOf(total));
        kpiSurveyValue.setText(String.valueOf(siteSurvey));
        kpiWonValue.setText(String.valueOf(won));
        kpiOverdueValue.setText(String.valueOf(overdue));
    }

    private void showDbError(String prefix, Throwable ex) {
        Throwable cause = (ex instanceof ExecutionException && ex.getCause() != null) ? ex.getCause() : ex;
        JOptionPane.showMessageDialog(
                this,
                prefix + ":\n" + cause.getMessage()
                        + "\n\nPastikan koneksi internet aktif dan port Supabase (5432/6543) tidak diblokir firewall.",
                "Kesalahan Basis Data",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private static String safeText(String value) {
        return (value == null || value.isBlank()) ? "-" : value.trim();
    }

    private record SyncResult(List<Lead> allLeads, List<Lead> visibleLeads) {
    }

    private record EditFormData(List<User> users, List<FollowupLog> logs) {
    }

    record DeleteLeadOutcome(boolean success, String message) {
    }
}
