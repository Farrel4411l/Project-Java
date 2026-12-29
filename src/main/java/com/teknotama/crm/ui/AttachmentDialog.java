package com.teknotama.crm.ui;

import com.teknotama.crm.dao.AttachmentDao;
import com.teknotama.crm.model.Lead;
import com.teknotama.crm.model.LeadAttachment;
import com.teknotama.crm.model.User;
import com.teknotama.crm.service.SupabaseStorageService;
import com.teknotama.crm.service.SupabaseStorageService.DeleteResult;
import com.teknotama.crm.service.SupabaseStorageService.DownloadResult;
import com.teknotama.crm.service.SupabaseStorageService.SignedUrlResult;
import com.teknotama.crm.service.SupabaseStorageService.UploadResult;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicLong;

/**
 * <h2>Dialog Manajemen &amp; Pratinjau Foto Bukti Lapangan — Two-Tier Storage ({@code UC-05}, {@code BR-07})</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 1 — Attachment Presentation Dialog ({@code com.teknotama.crm.ui}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-006}, {@code NFR.TCRM.01-001} (Signed URL 300 dtk, 0 {@code BYTEA}), {@code NFR.TCRM.01-003}.</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-016} ({@code UC-05}), Aturan Bisnis {@code BR-07} (.jpg/.jpeg/.png/.webp maks. 5 MB).</li>
 *     <li><b>Traceability SDD:</b> Section 5.2.1 ({@code AttachmentDialog}), Section 6.1.2 (Anti-Orphan Flow), Section 7.2, Section 8.2.</li>
 *     <li><b>Sintaks &amp; Konsep Java Swing Kunci:</b>
 *         <ul>
 *             <li>{@link JSplitPane} horizontal membagi daftar metadata ({@link JTable} + {@link AbstractTableModel}) di kiri
 *                 dan pratinjau gambar ({@link ImageIO} + {@link ImageIcon}) di kanan tanpa koordinat absolut.</li>
 *             <li>{@link SwingWorker} menjalankan seluruh upload, generate Signed URL, download pratinjau, dan hapus objek
 *                 di latar belakang agar Event Dispatch Thread (EDT) tidak pernah membeku.</li>
 *             <li>{@link AtomicLong} mencegah race condition pratinjau ketika pengguna berpindah baris lampiran secara cepat.</li>
 *             <li>Alur hapus anti-<i>orphan</i>: hapus objek di Supabase Storage dahulu; bila berhasil barulah hapus metadata PostgreSQL.</li>
 *         </ul>
 *     </li>
 * </ul>
 */
public class AttachmentDialog extends JDialog {

    private static final int PREVIEW_EXPIRES_SECONDS = SupabaseStorageService.DEFAULT_SIGNED_URL_EXPIRES_SECONDS;

    private final Lead lead;
    private final User currentUser;
    private final AttachmentDao attachmentDao;
    private final SupabaseStorageService storageService;

    private final AttachmentTableModel tableModel = new AttachmentTableModel();
    private final JTable attachmentTable = new JTable(tableModel);
    private final JLabel statusBannerLabel = new JLabel("Memuat daftar lampiran foto bukti...");
    private final JProgressBar progressBar = new JProgressBar();

    private final JLabel previewImageLabel = new JLabel("Pilih satu foto bukti pada daftar di kiri untuk pratinjau.", SwingConstants.CENTER);
    private final JLabel previewMetaLabel = new JLabel(" ");
    private final JScrollPane previewScrollPane = new JScrollPane(previewImageLabel);

    private final JButton uploadButton = new JButton("Unggah Foto Bukti");
    private final JButton deleteButton = new JButton("Hapus Lampiran");
    private final JButton refreshButton = new JButton("Muat Ulang");

    private final AtomicLong previewRequestSeq = new AtomicLong(0);

    public AttachmentDialog(
            JFrame owner,
            Lead lead,
            User currentUser,
            AttachmentDao attachmentDao,
            SupabaseStorageService storageService
    ) {
        super(owner, "Foto Bukti Lapangan (Two-Tier Storage) — " + (lead != null ? lead.getCompanyName() : ""), true);
        this.lead = lead;
        this.currentUser = currentUser;
        this.attachmentDao = attachmentDao;
        this.storageService = storageService;

        initUi();
        loadAttachmentsAsync(null);
    }

    private void initUi() {
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(920, 580));
        setPreferredSize(new Dimension(980, 620));

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));
        setContentPane(root);

        // NORTH: Header informasi prospek, aturan BR-07 & indikator proses SwingWorker
        JPanel northPanel = new JPanel();
        northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));

        String docLabel = lead.getDocStatus() != null ? lead.getDocStatus().getLabel() : "-";
        JLabel titleLabel = new JLabel(
                "Foto Bukti Pekerjaan: " + lead.getCompanyName() + " | Status Dok. Tagihan: " + docLabel
        );
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 14f));

        JLabel ruleLabel = new JLabel(
                "Arsitektur Two-Tier (BR-07): Biner foto (.jpg/.jpeg/.png/.webp maks. 5 MB) ke private bucket '"
                        + storageService.getBucket() + "'; PostgreSQL hanya menyimpan storage_path."
        );
        ruleLabel.setForeground(new Color(0x47, 0x55, 0x69));
        ruleLabel.setFont(ruleLabel.getFont().deriveFont(11.5f));

        statusBannerLabel.setBorder(BorderFactory.createEmptyBorder(6, 0, 4, 0));
        statusBannerLabel.setFont(statusBannerLabel.getFont().deriveFont(Font.BOLD, 12f));
        progressBar.setIndeterminate(true);

        northPanel.add(titleLabel);
        northPanel.add(ruleLabel);
        northPanel.add(statusBannerLabel);
        northPanel.add(progressBar);
        root.add(northPanel, BorderLayout.NORTH);

        // CENTER: JSplitPane Horizontal (Kiri: Daftar Lampiran & Tombol; Kanan: Pratinjau Gambar Signed URL)
        attachmentTable.setRowHeight(26);
        attachmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        attachmentTable.setFillsViewportHeight(true);
        attachmentTable.getTableHeader().setReorderingAllowed(false);
        configureTableColumns();

        attachmentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedPreviewAsync();
            }
        });

        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        uploadButton.setFont(uploadButton.getFont().deriveFont(Font.BOLD));
        uploadButton.addActionListener(e -> onUploadPhoto());
        deleteButton.addActionListener(e -> onDeleteSelectedAttachment());
        refreshButton.addActionListener(e -> loadAttachmentsAsync(getSelectedAttachmentId()));
        leftActions.add(uploadButton);
        leftActions.add(deleteButton);
        leftActions.add(refreshButton);

        JPanel leftPanel = new JPanel(new BorderLayout(6, 6));
        leftPanel.setBorder(BorderFactory.createTitledBorder("Daftar Lampiran Foto (lead_attachments)"));
        leftPanel.add(new JScrollPane(attachmentTable), BorderLayout.CENTER);
        leftPanel.add(leftActions, BorderLayout.SOUTH);

        previewImageLabel.setForeground(new Color(0x64, 0x74, 0x8B));
        previewScrollPane.getViewport().setBackground(new Color(0xF8, 0xFA, 0xFC));
        previewMetaLabel.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 2));
        previewMetaLabel.setForeground(new Color(0x47, 0x55, 0x69));
        previewMetaLabel.setFont(previewMetaLabel.getFont().deriveFont(11f));

        JPanel rightPanel = new JPanel(new BorderLayout(6, 6));
        rightPanel.setBorder(BorderFactory.createTitledBorder(
                "Pratinjau Foto Bukti (Signed URL " + PREVIEW_EXPIRES_SECONDS + " dtk)"
        ));
        rightPanel.add(previewScrollPane, BorderLayout.CENTER);
        rightPanel.add(previewMetaLabel, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setResizeWeight(0.48);
        splitPane.setOneTouchExpandable(true);
        root.add(splitPane, BorderLayout.CENTER);

        // SOUTH: Tombol Tutup
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        JButton closeBtn = new JButton("Tutup");
        closeBtn.addActionListener(e -> dispose());
        footer.add(closeBtn);
        root.add(footer, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(getOwner());
    }

    private void configureTableColumns() {
        TableColumnModel cm = attachmentTable.getColumnModel();
        cm.getColumn(0).setPreferredWidth(145);
        cm.getColumn(1).setPreferredWidth(65);
        cm.getColumn(2).setPreferredWidth(120);
        cm.getColumn(3).setPreferredWidth(100);
        cm.getColumn(4).setPreferredWidth(115);
    }

    private void loadAttachmentsAsync(Long selectAttachmentId) {
        setBusyState(true, "Memuat metadata lampiran dari Supabase PostgreSQL...");
        SwingWorker<List<LeadAttachment>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<LeadAttachment> doInBackground() throws Exception {
                return attachmentDao.findByLeadId(lead.getId());
            }

            @Override
            protected void done() {
                setBusyState(false, null);
                try {
                    List<LeadAttachment> rows = get();
                    tableModel.setRows(rows);
                    if (selectAttachmentId != null) {
                        selectById(selectAttachmentId);
                    }
                    if (!storageService.isConfigured()) {
                        statusBannerLabel.setForeground(new Color(0xB4, 0x53, 0x09));
                        statusBannerLabel.setText(
                                "Menampilkan " + rows.size() + " lampiran. Catatan: supabase.url/supabase.key belum diisi di config.properties."
                        );
                    } else {
                        statusBannerLabel.setForeground(new Color(0x05, 0x96, 0x69));
                        statusBannerLabel.setText("Ditemukan " + rows.size() + " foto bukti untuk " + lead.getCompanyName() + ".");
                    }
                    if (rows.isEmpty()) {
                        resetPreview("Belum ada foto bukti lapangan yang diunggah untuk prospek ini.");
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    statusBannerLabel.setForeground(new Color(0xB9, 0x1C, 0x1C));
                    statusBannerLabel.setText("Gagal memuat daftar lampiran: " + cause.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void onUploadPhoto() {
        if (!storageService.isConfigured()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Konfigurasi Supabase Object Storage (supabase.url dan supabase.key) belum diisi pada config.properties.\n"
                            + "Lihat config.example.properties untuk format pengisiannya.",
                    "Konfigurasi Storage Diperlukan",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Foto Bukti Pekerjaan Lapangan (Maks. 5 MB)");
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Berkas Gambar (.jpg, .jpeg, .png, .webp)", "jpg", "jpeg", "png", "webp"
        ));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path selectedPath = chooser.getSelectedFile().toPath();
        // Validasi tahap awal di sisi klien (ekstensi .jpg/.jpeg/.png/.webp & ukuran <= 5 MB sesuai BR-07)
        // sebelum menghabiskan kuota upload jaringan ke Supabase Storage.
        List<String> validationErrors = storageService.validateImageFile(selectedPath);
        if (!validationErrors.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    String.join("\n", validationErrors),
                    "Validasi Foto Bukti Gagal (BR-07)",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Object captionInput = JOptionPane.showInputDialog(
                this,
                "Masukkan keterangan singkat / lokasi foto (opsional):",
                "Caption Foto Bukti — " + selectedPath.getFileName(),
                JOptionPane.PLAIN_MESSAGE,
                null,
                null,
                ""
        );
        if (captionInput == null) {
            return;
        }
        String caption = captionInput.toString().trim();
        long uploaderId = currentUser != null && currentUser.getId() > 0 ? currentUser.getId() : 1L;

        setBusyState(true, "Mengunggah foto ke private bucket Supabase Storage & menyimpan metadata...");
        // Two-Tier Upload via SwingWorker: (1) unggah biner ke private bucket -> (2) simpan storage_path ke PostgreSQL.
        SwingWorker<UploadOutcome, Void> worker = new SwingWorker<>() {
            @Override
            protected UploadOutcome doInBackground() {
                UploadResult upload = storageService.uploadImage(lead.getId(), selectedPath);
                if (!upload.success()) {
                    return new UploadOutcome(false, null, upload.message());
                }

                LeadAttachment meta = new LeadAttachment(
                        lead.getId(),
                        uploaderId,
                        selectedPath.getFileName().toString(),
                        upload.mimeType(),
                        upload.sizeBytes(),
                        upload.bucket(),
                        upload.storagePath(),
                        caption
                );
                try {
                    LeadAttachment inserted = attachmentDao.insert(meta);
                    return new UploadOutcome(true, inserted, "Foto bukti berhasil diunggah dan dicatat ke basis data.");
                } catch (Exception dbEx) {
                    // Rollback objek bucket bila pencatatan metadata PostgreSQL gagal agar tidak ada orphan file.
                    storageService.deleteObject(upload.storagePath());
                    return new UploadOutcome(false, null, "Gagal menyimpan metadata lampiran ke PostgreSQL: " + dbEx.getMessage());
                }
            }

            @Override
            protected void done() {
                setBusyState(false, null);
                try {
                    UploadOutcome outcome = get();
                    if (outcome.success()) {
                        statusBannerLabel.setForeground(new Color(0x05, 0x96, 0x69));
                        statusBannerLabel.setText(outcome.message());
                        Long newId = outcome.attachment() != null ? outcome.attachment().getId() : null;
                        loadAttachmentsAsync(newId);
                    } else {
                        statusBannerLabel.setForeground(new Color(0xB9, 0x1C, 0x1C));
                        statusBannerLabel.setText("Unggah gagal.");
                        JOptionPane.showMessageDialog(
                                AttachmentDialog.this,
                                outcome.message(),
                                "Gagal Mengunggah Foto Bukti",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    statusBannerLabel.setForeground(new Color(0xB9, 0x1C, 0x1C));
                    statusBannerLabel.setText("Terjadi kesalahan saat mengunggah foto.");
                    JOptionPane.showMessageDialog(
                            AttachmentDialog.this,
                            cause.getMessage(),
                            "Kesalahan Unggah",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };
        worker.execute();
    }

    private void onDeleteSelectedAttachment() {
        LeadAttachment selected = getSelectedAttachment();
        if (selected == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih satu lampiran foto pada daftar terlebih dahulu untuk dihapus.",
                    "Tidak Ada Lampiran Dipilih",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Hapus foto bukti \"" + selected.getFileName() + "\"?\n"
                        + "Berkas di Supabase Storage dan metadata di basis data akan dihapus permanen.",
                "Konfirmasi Hapus Lampiran",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        setBusyState(true, "Menghapus objek dari Supabase Storage lalu membersihkan metadata PostgreSQL...");
        SwingWorker<DeleteOutcome, Void> worker = new SwingWorker<>() {
            @Override
            protected DeleteOutcome doInBackground() throws Exception {
                // Anti-Orphan Flow (SDD Section 6.1.2): hapus objek di bucket dahulu sebelum menghapus baris DB.
                DeleteResult storageDelete = storageService.deleteObject(selected.getStoragePath());
                if (!storageDelete.success()) {
                    return new DeleteOutcome(
                            false,
                            "Penghapusan dibatalkan untuk mencegah orphan file.\n" + storageDelete.message()
                    );
                }
                boolean deletedDb = attachmentDao.delete(selected.getId());
                if (!deletedDb) {
                    return new DeleteOutcome(false, "Objek bucket dibersihkan, namun baris metadata sudah tidak ditemukan di database.");
                }
                return new DeleteOutcome(true, "Foto bukti \"" + selected.getFileName() + "\" berhasil dihapus bersih.");
            }

            @Override
            protected void done() {
                setBusyState(false, null);
                try {
                    DeleteOutcome outcome = get();
                    if (outcome.success()) {
                        resetPreview("Lampiran telah dihapus. Pilih foto lain untuk pratinjau.");
                        loadAttachmentsAsync(null);
                        statusBannerLabel.setForeground(new Color(0x05, 0x96, 0x69));
                        statusBannerLabel.setText(outcome.message());
                    } else {
                        statusBannerLabel.setForeground(new Color(0xB9, 0x1C, 0x1C));
                        statusBannerLabel.setText("Gagal menghapus lampiran.");
                        JOptionPane.showMessageDialog(
                                AttachmentDialog.this,
                                outcome.message(),
                                "Penghapusan Lampiran Gagal",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(
                            AttachmentDialog.this,
                            "Kesalahan saat menghapus lampiran:\n" + cause.getMessage(),
                            "Kesalahan Hapus Lampiran",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };
        worker.execute();
    }

    private void loadSelectedPreviewAsync() {
        LeadAttachment selected = getSelectedAttachment();
        long reqId = previewRequestSeq.incrementAndGet();
        if (selected == null) {
            resetPreview("Pilih satu foto bukti pada daftar di kiri untuk pratinjau.");
            return;
        }

        String metaInfo = "Berkas: " + safeText(selected.getFileName())
                + " (" + selected.getFormattedSize() + ")"
                + " | Pengunggah: " + safeText(selected.getUploadedByName())
                + " | Bucket: " + safeText(selected.getStorageBucket())
                + " | Path: " + safeText(selected.getStoragePath());
        previewMetaLabel.setText(metaInfo);

        if (!storageService.isConfigured()) {
            previewImageLabel.setIcon(null);
            previewImageLabel.setText("Pratinjau tidak tersedia: supabase.url / supabase.key belum diisi di config.properties.");
            return;
        }

        previewImageLabel.setIcon(null);
        previewImageLabel.setText("Meminta Signed URL & mengunduh pratinjau gambar...");

        SwingWorker<PreviewOutcome, Void> worker = new SwingWorker<>() {
            @Override
            protected PreviewOutcome doInBackground() {
                // 1. Minta token Signed URL sementara (berumur 300 detik) karena bucket lead-docs tertutup dari akses publik.
                SignedUrlResult signedRes = storageService.createSignedUrl(selected.getStoragePath(), PREVIEW_EXPIRES_SECONDS);
                if (!signedRes.success()) {
                    return new PreviewOutcome(false, null, signedRes.message());
                }
                // 2. Unduh byte gambar melalui Signed URL tersebut, lalu kecilkan proporsional dengan interpolasi bilinear.
                DownloadResult dlRes = storageService.downloadBytesFromUrl(signedRes.signedUrl());
                if (!dlRes.success()) {
                    return new PreviewOutcome(false, null, dlRes.message());
                }
                try {
                    BufferedImage rawImg = ImageIO.read(new ByteArrayInputStream(dlRes.data()));
                    if (rawImg == null) {
                        return new PreviewOutcome(
                                false,
                                null,
                                "Format gambar (" + safeText(selected.getMimeType())
                                        + ") belum didukung codec ImageIO bawaan JVM, namun berkas tetap tersimpan aman di cloud."
                        );
                    }
                    int maxW = Math.max(380, previewScrollPane.getViewport().getWidth() - 20);
                    int maxH = Math.max(280, previewScrollPane.getViewport().getHeight() - 20);
                    BufferedImage scaled = scaleProportionally(rawImg, maxW, maxH);
                    return new PreviewOutcome(true, new ImageIcon(scaled), "Pratinjau dimuat.");
                } catch (Exception ex) {
                    return new PreviewOutcome(false, null, "Gagal mendekode gambar pratinjau: " + ex.getMessage());
                }
            }

            @Override
            protected void done() {
                // Abaikan hasil pekerja lama jika pengguna sudah mengklik baris lampiran lain.
                if (reqId != previewRequestSeq.get()) {
                    return;
                }
                try {
                    PreviewOutcome outcome = get();
                    if (outcome.success() && outcome.icon() != null) {
                        previewImageLabel.setText(null);
                        previewImageLabel.setIcon(outcome.icon());
                    } else {
                        previewImageLabel.setIcon(null);
                        previewImageLabel.setText(outcome.message());
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    previewImageLabel.setIcon(null);
                    previewImageLabel.setText("Gagal memuat pratinjau gambar.");
                }
            }
        };
        worker.execute();
    }

    private static BufferedImage scaleProportionally(BufferedImage src, int maxWidth, int maxHeight) {
        int srcW = src.getWidth();
        int srcH = src.getHeight();
        if (srcW <= 0 || srcH <= 0) {
            return src;
        }
        double scale = Math.min(1.0, Math.min((double) maxWidth / srcW, (double) maxHeight / srcH));
        int targetW = Math.max(1, (int) Math.round(srcW * scale));
        int targetH = Math.max(1, (int) Math.round(srcH * scale));
        if (targetW == srcW && targetH == srcH) {
            return src;
        }

        BufferedImage resized = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = resized.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.drawImage(src, 0, 0, targetW, targetH, null);
        g2.dispose();
        return resized;
    }

    private LeadAttachment getSelectedAttachment() {
        int viewRow = attachmentTable.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = attachmentTable.convertRowIndexToModel(viewRow);
        return tableModel.getRowAt(modelRow);
    }

    private Long getSelectedAttachmentId() {
        LeadAttachment selected = getSelectedAttachment();
        return selected != null ? selected.getId() : null;
    }

    private void selectById(long id) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            LeadAttachment row = tableModel.getRowAt(i);
            if (row != null && row.getId() == id) {
                attachmentTable.setRowSelectionInterval(i, i);
                return;
            }
        }
    }

    private void resetPreview(String message) {
        previewImageLabel.setIcon(null);
        previewImageLabel.setText(message);
        previewMetaLabel.setText(" ");
    }

    private void setBusyState(boolean busy, String bannerText) {
        progressBar.setVisible(busy);
        uploadButton.setEnabled(!busy);
        deleteButton.setEnabled(!busy);
        refreshButton.setEnabled(!busy);
        if (bannerText != null) {
            statusBannerLabel.setForeground(new Color(0x1D, 0x4E, 0xD8));
            statusBannerLabel.setText(bannerText);
        }
    }

    private static String safeText(String val) {
        return (val == null || val.isBlank()) ? "-" : val.trim();
    }

    private record UploadOutcome(boolean success, LeadAttachment attachment, String message) {
    }

    private record DeleteOutcome(boolean success, String message) {
    }

    private record PreviewOutcome(boolean success, ImageIcon icon, String message) {
    }

    private static final class AttachmentTableModel extends AbstractTableModel {

        private static final String[] COLUMNS = {"Nama Berkas", "Ukuran", "Caption", "Pengunggah", "Waktu Unggah"};
        private List<LeadAttachment> rows = new ArrayList<>();

        void setRows(List<LeadAttachment> items) {
            this.rows = items == null ? new ArrayList<>() : new ArrayList<>(items);
            fireTableDataChanged();
        }

        LeadAttachment getRowAt(int rowIndex) {
            if (rowIndex < 0 || rowIndex >= rows.size()) {
                return null;
            }
            return rows.get(rowIndex);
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
        public boolean isCellEditable(int rowIndex, int columnIndex) {
            return false;
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            LeadAttachment row = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> safeText(row.getFileName());
                case 1 -> row.getFormattedSize();
                case 2 -> safeText(row.getCaption());
                case 3 -> safeText(row.getUploadedByName());
                case 4 -> safeText(row.getUploadedAt());
                default -> "";
            };
        }
    }
}
