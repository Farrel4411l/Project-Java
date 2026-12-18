package com.teknotama.crm.ui;

import com.teknotama.crm.dao.FollowupLogDao;
import com.teknotama.crm.dao.LeadDao;
import com.teknotama.crm.model.DocBillingStatus;
import com.teknotama.crm.model.FollowupLog;
import com.teknotama.crm.model.Lead;
import com.teknotama.crm.model.LeadStatus;
import com.teknotama.crm.model.ServiceCategory;
import com.teknotama.crm.model.User;
import com.teknotama.crm.service.LeadValidator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * <h2>Dialog Modal Formulir Tambah &amp; Ubah Prospek Multi-User ({@code UC-02}, {@code UC-03})</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 1 — Presentation / Swing Form ({@code com.teknotama.crm.ui}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-002} (CRUD + validasi + audit user), {@code UR.TCRM.01-003} (6 status),
 *         {@code UR.TCRM.01-004} (log bertanggal append-only), {@code UR.TCRM.01-005} (kendala), {@code UR.TCRM.01-006} (status dok. tagihan).</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-005..009}, {@code SRS.TCRM.01-011..015}, {@code BR-01} s.d. {@code BR-04}.</li>
 *     <li><b>Traceability SDD:</b> Section 5.2.1.2 ({@code LeadFormDialog}), Section 7.1 ({@code GridBagLayout}), Section 7.2.</li>
 *     <li><b>Sintaks &amp; Konsep Java Swing Kunci:</b>
 *         <ul>
 *             <li>{@link GridBagLayout} + {@link GridBagConstraints} ({@code gridx/gridy}, {@code weightx/weighty}, {@code fill = HORIZONTAL/BOTH})
 *                 menciptakan formulir responsif dua kolom bebas koordinat absolut.</li>
 *             <li>{@code blockerReasonCombo.setEditable(true)}: mengizinkan memilih daftar kendala umum atau mengetik bebas alasan spesifik.</li>
 *             <li>Staging {@code pendingNewLogs}: entri baru dari tombol {@code + Catat Log Follow-Up Hari Ini} dikumpulkan
 *                 lalu disimpan permanen via {@code logDao.insertLog()} ketika seluruh validasi formulir lolos.</li>
 *             <li>Validasi sinkron via {@link LeadValidator} sebelum membuka {@link SwingWorker} penyimpanan ke Supabase Cloud.</li>
 *         </ul>
 *     </li>
 * </ul>
 */
public class LeadFormDialog extends JDialog {

    private static final String[] COMMON_BLOCKERS = {
            "",
            "Tidak Ada Kendala",
            "Menunggu Keputusan / Budget Klien",
            "Harga Penawaran Belum Cocok",
            "Kendala Teknis Lokasi / Site Survey",
            "Klien Sulit Dihubungi / Belum Respons",
            "Kalah Kompetitor",
            "Jadwal Proyek Klien Ditunda"
    };

    private final User currentUser;
    private final List<User> allUsers;
    private final LeadDao leadDao;
    private final FollowupLogDao logDao;
    private final LeadValidator validator;
    private final Lead existingLead;
    private final List<FollowupLog> existingLogs;
    // Menyimpan log baru yang ditambahkan selama dialog terbuka agar tidak menimpa log lama di Supabase.
    private final List<FollowupLog> pendingNewLogs = new ArrayList<>();

    private final JTextField companyField = new JTextField(28);
    private final JTextField picField = new JTextField(28);
    private final JTextField emailField = new JTextField(28);
    private final JTextField whatsappField = new JTextField(28);
    private final JTextField locationField = new JTextField(28);
    private final JComboBox<ServiceCategory> categoryCombo = new JComboBox<>(ServiceCategory.values());
    private final JComboBox<LeadStatus> statusCombo = new JComboBox<>(LeadStatus.values());
    private final JTextField followupDateField = new JTextField(16);
    private final JComboBox<User> assignedToCombo = new JComboBox<>();
    private final JComboBox<String> blockerReasonCombo = new JComboBox<>(COMMON_BLOCKERS);
    private final JComboBox<DocBillingStatus> docStatusCombo = new JComboBox<>(DocBillingStatus.values());
    private final JTextArea boqArea = new JTextArea(3, 28);
    private final JTextArea timelineArea = new JTextArea(4, 28);
    private final JTextArea notesArea = new JTextArea(3, 28);

    private JButton saveButton;
    private JButton cancelButton;
    private JButton addLogButton;

    private boolean saved = false;

    /** Konstruktor fleksibel untuk mode Tambah ({@code existingLead == null}) maupun Ubah ({@code existingLead != null}). */
    public LeadFormDialog(
            JFrame owner,
            User currentUser,
            List<User> allUsers,
            LeadDao leadDao,
            FollowupLogDao logDao,
            LeadValidator validator,
            Lead existingLead,
            List<FollowupLog> existingLogs
    ) {
        super(owner, existingLead == null ? "Tambah Prospek B2B Baru" : "Ubah Data Prospek B2B", true);
        this.currentUser = currentUser;
        this.allUsers = allUsers != null ? allUsers : List.of();
        this.leadDao = leadDao;
        this.logDao = logDao;
        this.validator = validator;
        this.existingLead = existingLead;
        this.existingLogs = existingLogs != null ? existingLogs : List.of();
        initUi();
        populateUsers();
        if (existingLead != null) {
            populateFields(existingLead);
        } else {
            refreshTimelineDisplay();
        }
    }

    public boolean isSaved() {
        return saved;
    }

    private void initUi() {
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(640, 720));

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));
        setContentPane(root);

        String auditInfo = (existingLead != null && existingLead.getUpdatedByName() != null && !existingLead.getUpdatedByName().isBlank())
                ? "<br>Terakhir diperbarui oleh: <b>" + existingLead.getUpdatedByName() + "</b> pada " + nonNull(existingLead.getUpdatedAt())
                : "";
        JLabel hintLabel = new JLabel(
                "<html><i>Kolom bertanda (*) wajib diperhatikan: Nama Perusahaan wajib, minimal 1 kontak (Email/WhatsApp), "
                        + "dan Tanggal Follow-Up YYYY-MM-DD wajib untuk status aktif.</i>" + auditInfo + "</html>"
        );
        hintLabel.setForeground(new Color(71, 85, 105));
        hintLabel.setFont(hintLabel.getFont().deriveFont(11.5f));
        root.add(hintLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;

        blockerReasonCombo.setEditable(true);
        blockerReasonCombo.setToolTipText("Pilih dari daftar atau ketik alasan kendala kunjungan/closing");
        boqArea.setLineWrap(true);
        boqArea.setWrapStyleWord(true);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        timelineArea.setEditable(false);
        timelineArea.setLineWrap(true);
        timelineArea.setWrapStyleWord(true);
        timelineArea.setBackground(new Color(0xF8, 0xFA, 0xFC));
        followupDateField.setToolTipText("Format wajib: YYYY-MM-DD, contoh 2026-12-20");

        int row = 0;
        addFieldRow(formPanel, gbc, row++, "Nama Perusahaan *", companyField);
        addFieldRow(formPanel, gbc, row++, "Nama PIC Klien", picField);
        addFieldRow(formPanel, gbc, row++, "Email *", emailField);
        addFieldRow(formPanel, gbc, row++, "No. WhatsApp *", whatsappField);
        addFieldRow(formPanel, gbc, row++, "Lokasi Proyek", locationField);
        addFieldRow(formPanel, gbc, row++, "Kategori Layanan *", categoryCombo);
        addFieldRow(formPanel, gbc, row++, "Status Pipeline *", statusCombo);
        addFieldRow(formPanel, gbc, row++, "Tanggal Follow-Up (YYYY-MM-DD)", followupDateField);
        addFieldRow(formPanel, gbc, row++, "Penanggung Jawab (PIC Sales)", assignedToCombo);
        addFieldRow(formPanel, gbc, row++, "Kendala Kunjungan / Closing", blockerReasonCombo);
        addFieldRow(formPanel, gbc, row++, "Status Dokumentasi Penagihan", docStatusCombo);
        addCustomRow(formPanel, gbc, row++, "Ringkasan BOQ / Kebutuhan", new JScrollPane(boqArea));

        JPanel timelineWrapper = new JPanel(new BorderLayout(4, 4));
        JPanel timelineHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        addLogButton = new JButton("+ Catat Log Follow-Up Hari Ini");
        addLogButton.addActionListener(e -> addFollowupLog());
        timelineHeader.add(addLogButton);
        timelineWrapper.add(timelineHeader, BorderLayout.NORTH);
        timelineWrapper.add(new JScrollPane(timelineArea), BorderLayout.CENTER);
        addCustomRow(formPanel, gbc, row++, "Timeline Log Follow-Up Multi-User", timelineWrapper);

        addCustomRow(formPanel, gbc, row, "Ringkasan Catatan Cepat", new JScrollPane(notesArea));

        root.add(new JScrollPane(formPanel), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        cancelButton = new JButton("Batal");
        saveButton = new JButton(existingLead == null ? "Simpan Prospek" : "Simpan Perubahan");
        saveButton.setFont(saveButton.getFont().deriveFont(Font.BOLD));

        cancelButton.addActionListener(e -> dispose());
        saveButton.addActionListener(e -> onSave());

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        root.add(buttonPanel, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(saveButton);

        pack();
        setLocationRelativeTo(getOwner());
    }

    private void populateUsers() {
        assignedToCombo.removeAllItems();
        for (User u : allUsers) {
            assignedToCombo.addItem(u);
        }
        if (currentUser != null && !allUsers.contains(currentUser)) {
            assignedToCombo.addItem(currentUser);
        }
        if (existingLead == null && currentUser != null) {
            assignedToCombo.setSelectedItem(currentUser);
        }
    }

    // Menambahkan catatan log baru berstempel tanggal & pengguna aktif tanpa menghapus catatan historis lama (SRS.TCRM.01-013).
    private void addFollowupLog() {
        String note = JOptionPane.showInputDialog(
                this,
                "Masukkan ringkasan hasil komunikasi / kunjungan hari ini:",
                "Catat Riwayat Follow-Up",
                JOptionPane.PLAIN_MESSAGE
        );
        if (note == null || note.isBlank()) {
            return;
        }
        long authorId = currentUser != null ? currentUser.getId() : 0L;
        String authorName = currentUser != null ? currentUser.getDisplayName() : "Tim Marketing";
        FollowupLog newLog = new FollowupLog(
                existingLead != null ? existingLead.getId() : 0L,
                authorId,
                authorName,
                LocalDate.now(),
                note.trim()
        );
        pendingNewLogs.add(newLog);
        refreshTimelineDisplay();

        // Sinkronkan juga ke salesNotes agar tetap tersedia di tampilan ringkas & ekspor CSV.
        String stamp = newLog.formatTimelineEntry();
        String existingNote = notesArea.getText().trim();
        notesArea.setText(existingNote.isEmpty() ? stamp : stamp + "\n" + existingNote);
    }

    private void refreshTimelineDisplay() {
        StringBuilder sb = new StringBuilder();
        for (int i = pendingNewLogs.size() - 1; i >= 0; i--) {
            sb.append("[BARU] ").append(pendingNewLogs.get(i).formatTimelineEntry()).append('\n');
        }
        for (FollowupLog log : existingLogs) {
            sb.append(log.formatTimelineEntry()).append('\n');
        }
        if (sb.isEmpty()) {
            timelineArea.setText("Belum ada entri pada tabel followup_logs. Klik \"+ Catat Log Follow-Up Hari Ini\" untuk menambah.");
        } else {
            timelineArea.setText(sb.toString().trim());
        }
        timelineArea.setCaretPosition(0);
    }

    private void populateFields(Lead lead) {
        companyField.setText(nonNull(lead.getCompanyName()));
        picField.setText(nonNull(lead.getPicName()));
        emailField.setText(nonNull(lead.getEmail()));
        whatsappField.setText(nonNull(lead.getWhatsapp()));
        locationField.setText(nonNull(lead.getLocation()));
        if (lead.getServiceCategory() != null) {
            categoryCombo.setSelectedItem(lead.getServiceCategory());
        }
        if (lead.getStatus() != null) {
            statusCombo.setSelectedItem(lead.getStatus());
        }
        followupDateField.setText(nonNull(lead.getFollowupDate()));
        if (lead.getAssignedTo() != null) {
            for (int i = 0; i < assignedToCombo.getItemCount(); i++) {
                User u = assignedToCombo.getItemAt(i);
                if (u != null && u.getId() == lead.getAssignedTo()) {
                    assignedToCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
        blockerReasonCombo.setSelectedItem(nonNull(lead.getBlockerReason()));
        docStatusCombo.setSelectedItem(
                lead.getDocStatus() != null ? lead.getDocStatus() : DocBillingStatus.BELUM_ADA
        );
        boqArea.setText(nonNull(lead.getBoqSummary()));
        notesArea.setText(nonNull(lead.getSalesNotes()));
        notesArea.setCaretPosition(0);
        refreshTimelineDisplay();
    }

    private void addFieldRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, java.awt.Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel(labelText), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(comp, gbc);
    }

    private void addCustomRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, java.awt.Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        gbc.weighty = 0.0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel(labelText), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.weighty = 0.25;
        gbc.fill = GridBagConstraints.BOTH;
        panel.add(comp, gbc);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weighty = 0.0;
    }

    private void onSave() {
        Lead lead = buildLeadFromForm();
        // Validasi murni CPU dijalankan sinkron sebelum menyentuh jaringan Supabase.
        List<String> errors = validator.validate(lead);
        if (!errors.isEmpty()) {
            StringBuilder sb = new StringBuilder("Mohon perbaiki kesalahan input berikut:\n");
            for (String err : errors) {
                sb.append("• ").append(err).append("\n");
            }
            JOptionPane.showMessageDialog(
                    this,
                    sb.toString(),
                    "Validasi Input Gagal",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Persistensi ke tabel leads & followup_logs berjalan asinkron melalui SwingWorker.
        setSavingState(true);
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                long leadId;
                if (existingLead == null) {
                    Lead inserted = leadDao.insert(lead);
                    leadId = inserted.getId();
                } else {
                    lead.setId(existingLead.getId());
                    leadDao.update(lead);
                    leadId = existingLead.getId();
                }
                if (logDao != null && !pendingNewLogs.isEmpty()) {
                    for (FollowupLog pending : pendingNewLogs) {
                        pending.setLeadId(leadId);
                        if (pending.getAuthorId() <= 0 && currentUser != null) {
                            pending.setAuthorId(currentUser.getId());
                        }
                        logDao.insertLog(pending);
                    }
                }
                return null;
            }

            @Override
            protected void done() {
                setSavingState(false);
                try {
                    get();
                    saved = true;
                    dispose();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(
                            LeadFormDialog.this,
                            "Gagal menyimpan data prospek ke Supabase Cloud:\n" + cause.getMessage(),
                            "Kesalahan Basis Data",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };
        worker.execute();
    }

    private void setSavingState(boolean saving) {
        saveButton.setEnabled(!saving);
        cancelButton.setEnabled(!saving);
        addLogButton.setEnabled(!saving);
        saveButton.setText(saving ? "Menyimpan..." : (existingLead == null ? "Simpan Prospek" : "Simpan Perubahan"));
    }

    private Lead buildLeadFromForm() {
        Lead lead = new Lead();
        lead.setCompanyName(companyField.getText());
        lead.setPicName(picField.getText());
        lead.setEmail(emailField.getText());
        lead.setWhatsapp(whatsappField.getText());
        lead.setLocation(locationField.getText());
        lead.setServiceCategory((ServiceCategory) categoryCombo.getSelectedItem());
        lead.setStatus((LeadStatus) statusCombo.getSelectedItem());
        lead.setFollowupDate(followupDateField.getText());

        User selectedOwner = (User) assignedToCombo.getSelectedItem();
        if (selectedOwner != null && selectedOwner.getId() > 0) {
            lead.setAssignedTo(selectedOwner.getId());
        } else if (currentUser != null && currentUser.getId() > 0) {
            lead.setAssignedTo(currentUser.getId());
        }
        // Selalu catat siapa user aktif yang melakukan penyimpanan terakhir (SRS.TCRM.01-009).
        if (currentUser != null && currentUser.getId() > 0) {
            lead.setUpdatedBy(currentUser.getId());
        }

        Object blockerVal = blockerReasonCombo.getEditor().getItem();
        lead.setBlockerReason(blockerVal == null ? "" : blockerVal.toString());
        lead.setDocStatus((DocBillingStatus) docStatusCombo.getSelectedItem());
        lead.setBoqSummary(boqArea.getText());
        lead.setSalesNotes(notesArea.getText());
        return lead;
    }

    private static String nonNull(String s) {
        return s == null ? "" : s;
    }
}
