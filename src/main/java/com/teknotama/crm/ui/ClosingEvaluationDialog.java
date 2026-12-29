package com.teknotama.crm.ui;

import com.teknotama.crm.model.BlockerInsight;
import com.teknotama.crm.model.BlockerInsight.BlockerCluster;
import com.teknotama.crm.model.Lead;
import com.teknotama.crm.service.ClosingEvaluator;
import com.teknotama.crm.service.GeminiAiService;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutionException;

/**
 * <h2>Dialog Evaluasi Closing Deterministik &amp; Fitur AI #2 Blocker Insight ({@code UC-08})</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 1 — Presentation / Analytics Dialog ({@code com.teknotama.crm.ui}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-006}, {@code UR.TCRM.01-009}, {@code NFR.TCRM.01-003}.</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-023} (evaluasi deterministik), {@code SRS.TCRM.01-024} (AI #2 klaster semantik + 3 rekomendasi),
 *         Aturan Bisnis {@code BR-05} &amp; {@code BR-06}.</li>
 *     <li><b>Traceability SDD:</b> Section 5.2.1.3 ({@code ClosingEvaluationDialog}), Section 7.2, Section 8.3.</li>
 *     <li><b>Sintaks &amp; Konsep Java Swing Kunci:</b>
 *         <ul>
 *             <li>{@link GridLayout}{@code (1, 5, 8, 0)} menyusun 5 kartu KPI berjarak merata yang nilai angkanya dihitung
 *                 deterministik oleh {@link ClosingEvaluator} ({@code Locale.US} memastikan format titik desimal konsisten).</li>
 *             <li>Anonymous subclass {@link DefaultTableModel} meng-override {@code isCellEditable(...) -> false} agar sel tabel baca-saja.</li>
 *             <li>{@link JSplitPane} dan {@link JTabbedPane} memisahkan rekap manual, proyek Won belum siap tagih, serta analisis AI #2.</li>
 *             <li>{@link SwingWorker} menjalankan {@code aiService.analyzeBlockers} di latar tanpa mengubah 5 kartu KPI di atasnya.</li>
 *         </ul>
 *     </li>
 * </ul>
 */
public class ClosingEvaluationDialog extends JDialog {

    private static final String ALL_YEARS = "Semua Tahun";
    private static final String ALL_MONTHS = "Semua Bulan";
    private static final String[] MONTH_NAMES = {
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };

    private final List<Lead> allLeads;
    private final ClosingEvaluator evaluator;
    private final GeminiAiService aiService;

    private final JComboBox<Object> yearCombo = new JComboBox<>();
    private final JComboBox<Object> monthCombo = new JComboBox<>();
    private final JButton aiInsightButton = new JButton("Analisis Pola Kendala (AI)");

    private final JLabel totalVal = new JLabel("0");
    private final JLabel wonVal = new JLabel("0");
    private final JLabel lostVal = new JLabel("0");
    private final JLabel rateVal = new JLabel("0.0%");
    private final JLabel waitDocsVal = new JLabel("0");

    private final JTabbedPane tabbedPane = new JTabbedPane();
    private final JLabel aiStatusLabel = new JLabel("Klik \"Analisis Pola Kendala (AI)\" untuk mengelompokkan kendala periode terpilih secara semantik.");
    private final JProgressBar aiProgressBar = new JProgressBar();
    private final JTextArea aiRecommendationsArea = new JTextArea(5, 40);

    // Anonymous inner class menonaktifkan penyuntingan sel tabel langsung di UI.
    private final DefaultTableModel blockerTableModel = new DefaultTableModel(
            new Object[]{"Alasan Kendala Kunjungan / Closing", "Jumlah Prospek"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final DefaultTableModel wonDocsTableModel = new DefaultTableModel(
            new Object[]{"Perusahaan (Won)", "Lokasi", "Status Dokumentasi Penagihan"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final DefaultTableModel aiClusterTableModel = new DefaultTableModel(
            new Object[]{"Klaster Semantik", "Jumlah", "Proporsi", "Ringkasan Pola"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public ClosingEvaluationDialog(JFrame owner, List<Lead> allLeads, GeminiAiService aiService) {
        super(owner, "Evaluasi Closing Bulanan / Tahunan & AI Blocker Insight", true);
        this.allLeads = allLeads;
        this.evaluator = new ClosingEvaluator();
        this.aiService = aiService != null ? aiService : new GeminiAiService("", "", null);
        initUi();
        refreshEvaluation();
    }

    private void initUi() {
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(860, 600));

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));
        setContentPane(root);

        // NORTH: Filter Tahun/Bulan + Tombol AI + 5 Kartu KPI Deterministik (BR-05)
        JPanel northPanel = new JPanel();
        northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));

        JPanel filterRow = new JPanel(new BorderLayout(8, 0));
        filterRow.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        yearCombo.addItem(ALL_YEARS);
        for (Integer y : evaluator.extractAvailableYears(allLeads)) {
            yearCombo.addItem(y);
        }
        monthCombo.addItem(ALL_MONTHS);
        for (String m : MONTH_NAMES) {
            monthCombo.addItem(m);
        }

        yearCombo.addActionListener(e -> refreshEvaluation());
        monthCombo.addActionListener(e -> refreshEvaluation());

        filterBar.add(new JLabel("Periode Tahun:"));
        filterBar.add(yearCombo);
        filterBar.add(new JLabel("Bulan:"));
        filterBar.add(monthCombo);

        JPanel aiBtnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        aiInsightButton.setFont(aiInsightButton.getFont().deriveFont(Font.BOLD));
        aiInsightButton.addActionListener(e -> runAiBlockerInsight());
        aiBtnBar.add(aiInsightButton);

        filterRow.add(filterBar, BorderLayout.WEST);
        filterRow.add(aiBtnBar, BorderLayout.EAST);

        JPanel statsGrid = new JPanel(new GridLayout(1, 5, 8, 0));
        statsGrid.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        statsGrid.add(createStatCard("Total Prospek", totalVal, new Color(0xEF, 0xF6, 0xFF), new Color(0x1D, 0x4E, 0xD8)));
        statsGrid.add(createStatCard("Deal (Won)", wonVal, new Color(0xEC, 0xFD, 0xF5), new Color(0x05, 0x96, 0x69)));
        statsGrid.add(createStatCard("Gagal (Lost)", lostVal, new Color(0xFE, 0xF2, 0xF2), new Color(0xDC, 0x26, 0x26)));
        statsGrid.add(createStatCard("Closing Rate", rateVal, new Color(0xF5, 0xF3, 0xFF), new Color(0x6D, 0x28, 0xD9)));
        statsGrid.add(createStatCard("Won Dok. Belum Siap", waitDocsVal, new Color(0xFF, 0xFB, 0xEB), new Color(0xD9, 0x77, 0x06)));

        northPanel.add(filterRow);
        northPanel.add(statsGrid);
        root.add(northPanel, BorderLayout.NORTH);

        // CENTER: Tabbed Pane (Rekap Kendala Deterministik, Proyek Won Belum Siap Tagih, AI Blocker Insight)
        JTable blockerTable = new JTable(blockerTableModel);
        blockerTable.setRowHeight(26);
        blockerTable.setFillsViewportHeight(true);
        blockerTable.getColumnModel().getColumn(0).setPreferredWidth(540);
        blockerTable.getColumnModel().getColumn(1).setPreferredWidth(140);

        JTable wonDocsTable = new JTable(wonDocsTableModel);
        wonDocsTable.setRowHeight(26);
        wonDocsTable.setFillsViewportHeight(true);
        wonDocsTable.getColumnModel().getColumn(0).setPreferredWidth(260);
        wonDocsTable.getColumnModel().getColumn(1).setPreferredWidth(160);
        wonDocsTable.getColumnModel().getColumn(2).setPreferredWidth(240);

        JPanel aiPanel = buildAiInsightPanel();

        tabbedPane.addTab("Peringkat Alasan Kendala", new JScrollPane(blockerTable));
        tabbedPane.addTab("Proyek Won Belum Siap Tagih", new JScrollPane(wonDocsTable));
        tabbedPane.addTab("AI Blocker & Closing Insight", aiPanel);
        root.add(tabbedPane, BorderLayout.CENTER);

        // SOUTH: Close Button
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton closeBtn = new JButton("Tutup");
        closeBtn.addActionListener(e -> dispose());
        footer.add(closeBtn);
        root.add(footer, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(getOwner());
    }

    private JPanel buildAiInsightPanel() {
        JPanel container = new JPanel(new BorderLayout(8, 8));
        container.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel statusPanel = new JPanel();
        statusPanel.setLayout(new BoxLayout(statusPanel, BoxLayout.Y_AXIS));
        aiStatusLabel.setForeground(new Color(0x47, 0x55, 0x69));
        aiProgressBar.setIndeterminate(true);
        aiProgressBar.setVisible(false);
        statusPanel.add(aiStatusLabel);
        statusPanel.add(aiProgressBar);
        container.add(statusPanel, BorderLayout.NORTH);

        JTable clusterTable = new JTable(aiClusterTableModel);
        clusterTable.setRowHeight(26);
        clusterTable.setFillsViewportHeight(true);
        clusterTable.getColumnModel().getColumn(0).setPreferredWidth(180);
        clusterTable.getColumnModel().getColumn(1).setPreferredWidth(70);
        clusterTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        clusterTable.getColumnModel().getColumn(3).setPreferredWidth(440);

        aiRecommendationsArea.setEditable(false);
        aiRecommendationsArea.setLineWrap(true);
        aiRecommendationsArea.setWrapStyleWord(true);
        aiRecommendationsArea.setBackground(new Color(0xF8, 0xFA, 0xFC));
        aiRecommendationsArea.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        JPanel recPanel = new JPanel(new BorderLayout());
        recPanel.setBorder(BorderFactory.createTitledBorder("3 Rekomendasi Aksi Strategis (Human-in-the-Loop — BR-06)"));
        recPanel.add(new JScrollPane(aiRecommendationsArea), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(clusterTable),
                recPanel
        );
        split.setResizeWeight(0.56);
        container.add(split, BorderLayout.CENTER);
        return container;
    }

    private JPanel createStatCard(String titleText, JLabel valueLabel, Color bg, Color accent) {
        JPanel card = new JPanel(new BorderLayout(2, 2));
        card.setBackground(bg);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        JLabel title = new JLabel(titleText);
        title.setForeground(new Color(0x33, 0x41, 0x55));
        title.setFont(title.getFont().deriveFont(11.5f));
        valueLabel.setForeground(accent);
        valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, 18f));
        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    // Menghitung metrik & mengisi 2 tab deterministik setiap filter Tahun/Bulan diubah (juga mereset tab AI lama).
    private void refreshEvaluation() {
        Object yObj = yearCombo.getSelectedItem();
        Integer year = (yObj instanceof Integer i) ? i : null;
        int mIdx = monthCombo.getSelectedIndex();
        Integer month = mIdx > 0 ? mIdx : null;

        // 1. Hitung 5 indikator angka secara 100% DETERMINISTIK di Java (ClosingEvaluator, aturan BR-05)
        // agar persentase Closing Rate tidak pernah mengalami halusinasi angka LLM.
        ClosingEvaluator.EvaluationSummary summary = evaluator.evaluate(allLeads, year, month);
        totalVal.setText(String.valueOf(summary.totalLeads()));
        wonVal.setText(String.valueOf(summary.wonCount()));
        lostVal.setText(String.valueOf(summary.lostCount()));
        rateVal.setText(String.format(Locale.US, "%.1f%%", summary.closingRatePercent()));
        waitDocsVal.setText(String.valueOf(summary.wonWaitingDocsCount()));

        blockerTableModel.setRowCount(0);
        if (summary.blockerCounts().isEmpty()) {
            blockerTableModel.addRow(new Object[]{"Belum ada catatan kendala pada periode terpilih", 0});
        } else {
            for (Map.Entry<String, Long> entry : summary.blockerCounts().entrySet()) {
                blockerTableModel.addRow(new Object[]{entry.getKey(), entry.getValue()});
            }
        }

        wonDocsTableModel.setRowCount(0);
        if (summary.wonIncompleteDocsLeads().isEmpty()) {
            wonDocsTableModel.addRow(new Object[]{"Tidak ada proyek Won yang menunggu dokumentasi", "-", "-"});
        } else {
            for (Lead lead : summary.wonIncompleteDocsLeads()) {
                wonDocsTableModel.addRow(new Object[]{
                        lead.getCompanyName(),
                        lead.getLocation() != null && !lead.getLocation().isBlank() ? lead.getLocation() : "-",
                        lead.getDocStatus() != null ? lead.getDocStatus().getLabel() : "-"
                });
            }
        }

        aiClusterTableModel.setRowCount(0);
        aiRecommendationsArea.setText("");
        aiStatusLabel.setForeground(new Color(0x47, 0x55, 0x69));
        aiStatusLabel.setText("Klik \"Analisis Pola Kendala (AI)\" untuk mengelompokkan kendala periode "
                + buildPeriodLabel(year, month) + " secara semantik.");
    }

    // Menjalankan AI #2 (SRS.TCRM.01-024) secara asinkron di luar EDT; tidak mengubah angka deterministik BR-05.
    private void runAiBlockerInsight() {
        Object yObj = yearCombo.getSelectedItem();
        Integer year = (yObj instanceof Integer i) ? i : null;
        int mIdx = monthCombo.getSelectedIndex();
        Integer month = mIdx > 0 ? mIdx : null;
        String periodLabel = buildPeriodLabel(year, month);
        List<Lead> periodLeads = evaluator.filterByPeriod(allLeads, year, month);

        tabbedPane.setSelectedIndex(2);
        aiInsightButton.setEnabled(false);
        aiProgressBar.setVisible(true);
        aiStatusLabel.setForeground(new Color(0x1D, 0x4E, 0xD8));
        aiStatusLabel.setText("Menghubungi Gemini AI untuk analisis semantik kendala (" + periodLabel + ")...");

        SwingWorker<BlockerInsight, Void> worker = new SwingWorker<>() {
            @Override
            protected BlockerInsight doInBackground() {
                return aiService.analyzeBlockers(periodLeads, periodLabel);
            }

            @Override
            protected void done() {
                aiInsightButton.setEnabled(true);
                aiProgressBar.setVisible(false);
                try {
                    BlockerInsight insight = get();
                    aiClusterTableModel.setRowCount(0);
                    if (insight.clusters().isEmpty()) {
                        aiClusterTableModel.addRow(new Object[]{"-", 0, "-", insight.statusMessage()});
                    } else {
                        for (BlockerCluster c : insight.clusters()) {
                            aiClusterTableModel.addRow(new Object[]{
                                    c.category(),
                                    c.count(),
                                    c.percentage(),
                                    c.summary()
                            });
                        }
                    }

                    StringBuilder recText = new StringBuilder();
                    List<String> recs = insight.recommendations();
                    if (recs.isEmpty()) {
                        recText.append(insight.statusMessage());
                    } else {
                        for (int i = 0; i < recs.size(); i++) {
                            recText.append(i + 1).append(". ").append(recs.get(i)).append("\n");
                        }
                    }
                    aiRecommendationsArea.setText(recText.toString().trim());
                    aiRecommendationsArea.setCaretPosition(0);

                    aiStatusLabel.setForeground(insight.aiGenerated()
                            ? new Color(0x05, 0x96, 0x69)
                            : new Color(0xB4, 0x53, 0x09));
                    aiStatusLabel.setText(insight.statusMessage());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    aiStatusLabel.setForeground(new Color(0xB9, 0x1C, 0x1C));
                    aiStatusLabel.setText("Analisis AI dibatalkan.");
                } catch (ExecutionException ex) {
                    aiStatusLabel.setForeground(new Color(0xB9, 0x1C, 0x1C));
                    aiStatusLabel.setText("Terjadi kesalahan saat memanggil AI: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private String buildPeriodLabel(Integer year, Integer month) {
        if (year == null && month == null) {
            return "Semua Periode";
        }
        if (year != null && month == null) {
            return "Tahun " + year;
        }
        if (year != null) {
            return MONTH_NAMES[month - 1] + " " + year;
        }
        return "Bulan " + MONTH_NAMES[month - 1] + " (Semua Tahun)";
    }
}
