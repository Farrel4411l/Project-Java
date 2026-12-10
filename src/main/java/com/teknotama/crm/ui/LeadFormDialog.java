package com.teknotama.crm.ui;

import com.teknotama.crm.dao.LeadDao;
import com.teknotama.crm.model.DocBillingStatus;
import com.teknotama.crm.model.Lead;
import com.teknotama.crm.model.LeadStatus;
import com.teknotama.crm.model.ServiceCategory;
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
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Dialog modal tambah data prospek B2B dengan validasi input ketat, pencatatan kendala
 * kunjungan/closing, status dokumentasi penagihan, dan tombol tambah log follow-up bertanggal.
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

    private final LeadDao leadDao;
    private final LeadValidator validator;

    private final JTextField companyField = new JTextField(28);
    private final JTextField picField = new JTextField(28);
    private final JTextField emailField = new JTextField(28);
    private final JTextField whatsappField = new JTextField(28);
    private final JTextField locationField = new JTextField(28);
    private final JComboBox<ServiceCategory> categoryCombo = new JComboBox<>(ServiceCategory.values());
    private final JComboBox<LeadStatus> statusCombo = new JComboBox<>(LeadStatus.values());
    private final JTextField followupDateField = new JTextField(16);
    private final JComboBox<String> blockerReasonCombo = new JComboBox<>(COMMON_BLOCKERS);
    private final JComboBox<DocBillingStatus> docStatusCombo = new JComboBox<>(DocBillingStatus.values());
    private final JTextArea boqArea = new JTextArea(3, 28);
    private final JTextArea notesArea = new JTextArea(4, 28);

    private boolean saved = false;

    public LeadFormDialog(JFrame owner, LeadDao leadDao, LeadValidator validator) {
        super(owner, "Tambah Prospek B2B Baru", true);
        this.leadDao = leadDao;
        this.validator = validator;
        initUi();
    }

    public boolean isSaved() {
        return saved;
    }

    private void initUi() {
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(580, 650));

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));
        setContentPane(root);

        JLabel hintLabel = new JLabel(
                "<html><i>Kolom bertanda (*) wajib diperhatikan: Nama Perusahaan wajib, minimal 1 kontak (Email/WhatsApp), "
                        + "dan Tanggal Follow-Up format YYYY-MM-DD wajib jika status belum Won/Lost.</i></html>"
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
        followupDateField.setToolTipText("Format wajib: YYYY-MM-DD, contoh 2026-12-05");

        int row = 0;
        addFieldRow(formPanel, gbc, row++, "Nama Perusahaan *", companyField);
        addFieldRow(formPanel, gbc, row++, "Nama PIC", picField);
        addFieldRow(formPanel, gbc, row++, "Email *", emailField);
        addFieldRow(formPanel, gbc, row++, "No. WhatsApp *", whatsappField);
        addFieldRow(formPanel, gbc, row++, "Lokasi Proyek", locationField);
        addFieldRow(formPanel, gbc, row++, "Kategori Layanan *", categoryCombo);
        addFieldRow(formPanel, gbc, row++, "Status Pipeline *", statusCombo);
        addFieldRow(formPanel, gbc, row++, "Tanggal Follow-Up (YYYY-MM-DD)", followupDateField);
        addFieldRow(formPanel, gbc, row++, "Kendala Kunjungan / Closing", blockerReasonCombo);
        addFieldRow(formPanel, gbc, row++, "Status Dokumentasi Penagihan", docStatusCombo);
        addAreaRow(formPanel, gbc, row++, "Ringkasan BOQ / Kebutuhan", new JScrollPane(boqArea));

        JPanel notesWrapper = new JPanel(new BorderLayout(4, 4));
        JPanel notesHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        JButton addLogButton = new JButton("+ Catat Log Follow-Up Hari Ini");
        addLogButton.addActionListener(e -> appendTimestampedLog());
        notesHeader.add(addLogButton);
        notesWrapper.add(notesHeader, BorderLayout.NORTH);
        notesWrapper.add(new JScrollPane(notesArea), BorderLayout.CENTER);
        addCustomRow(formPanel, gbc, row, "Riwayat Komunikasi & Catatan Sales", notesWrapper);

        root.add(new JScrollPane(formPanel), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton cancelButton = new JButton("Batal");
        JButton saveButton = new JButton("Simpan Prospek");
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

    private void appendTimestampedLog() {
        String note = JOptionPane.showInputDialog(
                this,
                "Masukkan ringkasan hasil komunikasi / kunjungan hari ini:",
                "Catat Riwayat Follow-Up",
                JOptionPane.PLAIN_MESSAGE
        );
        if (note == null || note.isBlank()) {
            return;
        }
        LeadStatus currentStatus = (LeadStatus) statusCombo.getSelectedItem();
        String stamp = "[" + LocalDate.now() + " | " + (currentStatus != null ? currentStatus.getLabel() : "-") + "] ";
        String newEntry = stamp + note.trim();
        String existing = notesArea.getText().trim();
        notesArea.setText(existing.isEmpty() ? newEntry : existing + "\n" + newEntry);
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

    private void addAreaRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JScrollPane scroll) {
        addCustomRow(panel, gbc, row, labelText, scroll);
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

        try {
            leadDao.insert(lead);
            saved = true;
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menyimpan data prospek ke basis data:\n" + ex.getMessage(),
                    "Kesalahan Basis Data",
                    JOptionPane.ERROR_MESSAGE
            );
        }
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
        Object blockerVal = blockerReasonCombo.getEditor().getItem();
        lead.setBlockerReason(blockerVal == null ? "" : blockerVal.toString());
        lead.setDocStatus((DocBillingStatus) docStatusCombo.getSelectedItem());
        lead.setBoqSummary(boqArea.getText());
        lead.setSalesNotes(notesArea.getText());
        return lead;
    }
}
