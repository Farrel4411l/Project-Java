package com.teknotama.crm.ui;

import com.teknotama.crm.dao.FollowupLogDao;
import com.teknotama.crm.model.FollowupLog;
import com.teknotama.crm.model.FollowupSuggestion;
import com.teknotama.crm.model.Lead;
import com.teknotama.crm.service.GeminiAiService;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * Dialog Fitur AI #1 — AI Follow-Up Assistant (SRS.TCRM.01-020, BR-06 Human-in-the-Loop).
 * Memuat konteks riwayat komunikasi lintas anggota tim dari {@link FollowupLogDao} lalu memanggil
 * {@link GeminiAiService} secara asinkron ({@link SwingWorker}) untuk menyusun ringkasan handover
 * 2 kalimat dan draf pesan WhatsApp/Email siap salin tanpa mengirim otomatis.
 */
public class AiAssistantDialog extends JDialog {

    private final Lead lead;
    private final FollowupLogDao logDao;
    private final GeminiAiService aiService;

    private final JLabel statusBannerLabel = new JLabel("Mempersiapkan konteks riwayat komunikasi...");
    private final JProgressBar progressBar = new JProgressBar();
    private final JTextArea summaryArea = new JTextArea(4, 52);
    private final JTextArea whatsappArea = new JTextArea(8, 52);
    private final JTextArea emailArea = new JTextArea(10, 52);

    private final JButton copyWaButton = new JButton("Salin Draf WhatsApp");
    private final JButton copyEmailButton = new JButton("Salin Draf Email");
    private final JButton regenerateButton = new JButton("Muat Ulang Saran AI");

    public AiAssistantDialog(JFrame owner, Lead lead, FollowupLogDao logDao, GeminiAiService aiService) {
        super(owner, "AI Follow-Up Assistant — " + (lead != null ? lead.getCompanyName() : ""), true);
        this.lead = lead;
        this.logDao = logDao;
        this.aiService = aiService;
        initUi();
        loadAiAsync();
    }

    private void initUi() {
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(700, 560));

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));
        setContentPane(root);

        // NORTH: Info prospek, catatan BR-06 Human-in-the-Loop & status banner
        JPanel northPanel = new JPanel();
        northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));

        String pic = (lead.getPicName() != null && !lead.getPicName().isBlank()) ? lead.getPicName() : "-";
        String status = lead.getStatus() != null ? lead.getStatus().getLabel() : "-";
        JLabel titleLabel = new JLabel(
                "Bantu Follow-Up (AI) — " + lead.getCompanyName() + " | PIC: " + pic + " | Tahap: " + status
        );
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 14f));

        JLabel ruleNote = new JLabel(
                "Prinsip Human-in-the-Loop (BR-06): AI hanya menyusun ringkasan dan draf siap salin. Pengiriman pesan tetap Anda lakukan secara manual."
        );
        ruleNote.setForeground(new Color(0x47, 0x55, 0x69));
        ruleNote.setFont(ruleNote.getFont().deriveFont(11.5f));

        statusBannerLabel.setBorder(BorderFactory.createEmptyBorder(6, 0, 4, 0));
        statusBannerLabel.setFont(statusBannerLabel.getFont().deriveFont(Font.BOLD, 12f));

        progressBar.setIndeterminate(true);

        northPanel.add(titleLabel);
        northPanel.add(ruleNote);
        northPanel.add(statusBannerLabel);
        northPanel.add(progressBar);
        root.add(northPanel, BorderLayout.NORTH);

        // CENTER: Ringkasan Eksekutif 2 Kalimat + Tab Draf WA & Email
        JPanel centerPanel = new JPanel(new BorderLayout(8, 10));

        summaryArea.setEditable(false);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        summaryArea.setBackground(new Color(0xF8, 0xFA, 0xFC));
        summaryArea.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JPanel summaryPanel = new JPanel(new BorderLayout());
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Ringkasan Eksekutif Handover Lintas Tim (2 Kalimat)"));
        summaryPanel.add(new JScrollPane(summaryArea), BorderLayout.CENTER);
        centerPanel.add(summaryPanel, BorderLayout.NORTH);

        whatsappArea.setLineWrap(true);
        whatsappArea.setWrapStyleWord(true);
        whatsappArea.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        emailArea.setLineWrap(true);
        emailArea.setWrapStyleWord(true);
        emailArea.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        JTabbedPane draftTabs = new JTabbedPane();
        draftTabs.addTab("Draf Pesan WhatsApp (Dapat Disunting)", new JScrollPane(whatsappArea));
        draftTabs.addTab("Draf Email Formal (Dapat Disunting)", new JScrollPane(emailArea));
        centerPanel.add(draftTabs, BorderLayout.CENTER);

        root.add(centerPanel, BorderLayout.CENTER);

        // SOUTH: Tombol Salin ke Clipboard & Tutup
        JPanel footer = new JPanel(new BorderLayout());
        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        copyWaButton.setFont(copyWaButton.getFont().deriveFont(Font.BOLD));
        copyWaButton.addActionListener(e -> copyDraftToClipboard(whatsappArea.getText(), "Draf WhatsApp"));
        copyEmailButton.addActionListener(e -> copyDraftToClipboard(emailArea.getText(), "Draf Email"));
        regenerateButton.addActionListener(e -> loadAiAsync());
        leftActions.add(copyWaButton);
        leftActions.add(copyEmailButton);
        leftActions.add(regenerateButton);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        JButton closeBtn = new JButton("Tutup");
        closeBtn.addActionListener(e -> dispose());
        rightActions.add(closeBtn);

        footer.add(leftActions, BorderLayout.WEST);
        footer.add(rightActions, BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(getOwner());
    }

    public final void loadAiAsync() {
        setBusyState(true);
        statusBannerLabel.setForeground(new Color(0x1D, 0x4E, 0xD8));
        statusBannerLabel.setText("Mengambil riwayat log dari Supabase & menghubungi Gemini AI...");

        SwingWorker<FollowupSuggestion, Void> worker = new SwingWorker<>() {
            @Override
            protected FollowupSuggestion doInBackground() throws Exception {
                List<FollowupLog> logs = (logDao != null && lead.getId() > 0)
                        ? logDao.findByLeadId(lead.getId())
                        : List.of();
                return aiService.generateFollowupDraft(lead, logs);
            }

            @Override
            protected void done() {
                setBusyState(false);
                try {
                    FollowupSuggestion suggestion = get();
                    summaryArea.setText(suggestion.executiveSummary());
                    whatsappArea.setText(suggestion.whatsappDraft());
                    emailArea.setText(suggestion.emailDraft());
                    summaryArea.setCaretPosition(0);
                    whatsappArea.setCaretPosition(0);
                    emailArea.setCaretPosition(0);

                    if (suggestion.aiGenerated()) {
                        statusBannerLabel.setForeground(new Color(0x05, 0x96, 0x69));
                    } else {
                        statusBannerLabel.setForeground(new Color(0xB4, 0x53, 0x09));
                    }
                    statusBannerLabel.setText(suggestion.statusMessage());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    statusBannerLabel.setForeground(new Color(0xB9, 0x1C, 0x1C));
                    statusBannerLabel.setText("Pemanggilan AI Assistant dibatalkan.");
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    statusBannerLabel.setForeground(new Color(0xB9, 0x1C, 0x1C));
                    statusBannerLabel.setText("Gagal memuat konteks prospek: " + cause.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void copyDraftToClipboard(String text, String label) {
        if (text == null || text.isBlank()) {
            JOptionPane.showMessageDialog(this, label + " masih kosong.", "Salin Gagal", JOptionPane.WARNING_MESSAGE);
            return;
        }
        StringSelection selection = new StringSelection(text);
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
        JOptionPane.showMessageDialog(
                this,
                label + " telah disalin ke clipboard. Silakan tempel ke WhatsApp/Email Anda untuk ditinjau sebelum dikirim.",
                "Tersalin ke Clipboard",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void setBusyState(boolean busy) {
        progressBar.setVisible(busy);
        copyWaButton.setEnabled(!busy);
        copyEmailButton.setEnabled(!busy);
        regenerateButton.setEnabled(!busy);
    }
}
