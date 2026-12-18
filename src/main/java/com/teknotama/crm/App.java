package com.teknotama.crm;

import com.formdev.flatlaf.FlatLightLaf;
import com.teknotama.crm.config.ConfigLoader;
import com.teknotama.crm.config.DatabaseManager;
import com.teknotama.crm.dao.AttachmentDao;
import com.teknotama.crm.dao.FollowupLogDao;
import com.teknotama.crm.dao.LeadDao;
import com.teknotama.crm.dao.PostgresAttachmentDao;
import com.teknotama.crm.dao.PostgresFollowupLogDao;
import com.teknotama.crm.dao.PostgresLeadDao;
import com.teknotama.crm.dao.PostgresUserDao;
import com.teknotama.crm.dao.UserDao;
import com.teknotama.crm.model.User;
import com.teknotama.crm.service.GeminiAiService;
import com.teknotama.crm.service.SupabaseStorageService;
import com.teknotama.crm.ui.LoginDialog;
import com.teknotama.crm.ui.MainFrame;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.util.concurrent.ExecutionException;

/**
 * <h2>Entry Point Aplikasi Desktop — Teknotama B2B CRM (TCRM) v2.1</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 4 — Configuration &amp; Bootstrap ({@code com.teknotama.crm}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-001} (login &amp; sinkronisasi Supabase), {@code NFR.TCRM.01-001..003} (konfigurasi aman, portabilitas, respons UI).</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-001} (inisialisasi konfigurasi &amp; 4 tabel 3NF), {@code SRS.TCRM.01-002} (alur Login), {@code SRS.TCRM.01-016} (Two-Tier Storage), {@code UC-01}.</li>
 *     <li><b>Traceability SDD:</b> Section 3 (Arsitektur 4-Tier &amp; Two-Tier Storage), Section 5.2.4, Section 7.2 (Alur Navigasi UI).</li>
 *     <li><b>Sintaks &amp; Konsep Java Kunci:</b>
 *         {@code public final class} + konstruktor {@code private} (mencegah instansiasi kelas utilitas startup),
 *         {@code GraphicsEnvironment.isHeadless()} (deteksi mode CLI/server tanpa monitor),
 *         {@code SwingUtilities.invokeLater} (menjalankan GUI di Event Dispatch Thread / EDT),
 *         {@code SwingWorker} (eksekusi koneksi JDBC di thread latar belakang agar UI tidak membeku),
 *         serta lambda {@code Runnable} untuk alur ganti pengguna / logout.</li>
 * </ul>
 */
public final class App {

    // Konstruktor private mencegah kelas App di-new dari luar (Utility / Entry-Point pattern).
    private App() {
    }

    /**
     * Titik awal eksekusi JVM saat menjalankan {@code java -jar target/teknotama-crm.jar}.
     * Urutan eksekusi: (1) Pasang tema UI, (2) Baca {@code config.properties}, (3) Rakit dependensi DAO &amp; AI
     * (Dependency Injection manual), lalu (4) Jalankan alur inisialisasi + login di EDT.
     *
     * @param args argumen baris perintah (opsional, tidak digunakan)
     */
    public static void main(String[] args) {
        // Langkah 1: Pasang tema FlatLaf & label tombol Bahasa Indonesia sebelum komponen Swing dibuat.
        initLookAndFeel();

        // Langkah 2: Muat kredensial Supabase & Gemini API dari berkas eksternal config.properties (SRS.TCRM.01-001).
        ConfigLoader configLoader = ConfigLoader.loadDefault();
        if (!configLoader.hasDatabaseConfig()) {
            reportMissingConfig(configLoader);
            return;
        }

        // Langkah 3: Instansiasi komponen Layer 4 -> Layer 3 (DAO) -> Layer 2 (AI & Storage Service) berbasis antarmuka (SDD 5.2).
        DatabaseManager databaseManager = new DatabaseManager(configLoader);
        UserDao userDao = new PostgresUserDao(databaseManager);
        LeadDao leadDao = new PostgresLeadDao(databaseManager);
        FollowupLogDao logDao = new PostgresFollowupLogDao(databaseManager);
        AttachmentDao attachmentDao = new PostgresAttachmentDao(databaseManager);
        GeminiAiService aiService = new GeminiAiService(configLoader);
        SupabaseStorageService storageService = new SupabaseStorageService(configLoader);

        // Guard mode headless (berguna untuk smoke test CLI/CI tanpa display grafis).
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("Teknotama B2B CRM (TCRM) v2.1 siap dengan target: " + databaseManager.getDisplayTarget());
            return;
        }

        // Langkah 4: Seluruh komponen Swing WAJIB dibuat & dimanipulasi pada Event Dispatch Thread (EDT).
        SwingUtilities.invokeLater(() -> initializeAndLaunch(
                databaseManager, userDao, leadDao, logDao, attachmentDao, aiService, storageService
        ));
    }

    /**
     * Menampilkan dialog loading non-blocking sambil menyiapkan skema 3NF 4-tabel Supabase PostgreSQL
     * dan akun pengguna default pada thread terpisah menggunakan {@link SwingWorker}.
     */
    private static void initializeAndLaunch(
            DatabaseManager databaseManager,
            UserDao userDao,
            LeadDao leadDao,
            FollowupLogDao logDao,
            AttachmentDao attachmentDao,
            GeminiAiService aiService,
            SupabaseStorageService storageService
    ) {
        // Dialog progress sementara menggunakan BorderLayout (bebas absolute positioning).
        JDialog connectingDialog = new JDialog((java.awt.Frame) null, "Menghubungkan ke Supabase Cloud...", false);
        connectingDialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        panel.setPreferredSize(new Dimension(380, 95));
        panel.add(new JLabel("Menyiapkan koneksi & skema 4 tabel Supabase PostgreSQL..."), BorderLayout.NORTH);
        JProgressBar bar = new JProgressBar();
        bar.setIndeterminate(true);
        panel.add(bar, BorderLayout.CENTER);
        connectingDialog.setContentPane(panel);
        connectingDialog.pack();
        connectingDialog.setLocationRelativeTo(null);
        connectingDialog.setVisible(true);

        // SwingWorker<Void, Void>: operasi jaringan JDBC berjalan di worker thread (doInBackground),
        // sedangkan pembaruan UI / buka LoginDialog otomatis kembali ke EDT di metode done().
        SwingWorker<Void, Void> initWorker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                databaseManager.initializeSchema();
                userDao.seedDefaultUsersIfEmpty();
                return null;
            }

            @Override
            protected void done() {
                connectingDialog.dispose();
                try {
                    // get() memicu ExecutionException bila terjadi SQLException di doInBackground().
                    get();
                    openLoginAndMainFrame(databaseManager, userDao, leadDao, logDao, attachmentDao, aiService, storageService);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(
                            null,
                            "Gagal terhubung ke basis data Supabase PostgreSQL:\n" + cause.getMessage()
                                    + "\n\nPeriksa:\n"
                                    + "1. Kredensial & URL pada berkas config.properties (sslmode=require).\n"
                                    + "2. Koneksi internet / hotspot (pastikan port 5432 atau 6543 tidak diblokir firewall).",
                            "Kesalahan Koneksi Supabase",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };
        initWorker.execute();
    }

    /**
     * Memunculkan {@link LoginDialog} secara modal (UC-01) lalu membuka {@link MainFrame} bila login valid.
     * Parameter terakhir mengirim callback rekursif {@code Runnable} agar tombol Logout pada MainFrame
     * dapat kembali membuka dialog login untuk pergantian Pengguna A &lt;-&gt; Pengguna B.
     */
    private static void openLoginAndMainFrame(
            DatabaseManager databaseManager,
            UserDao userDao,
            LeadDao leadDao,
            FollowupLogDao logDao,
            AttachmentDao attachmentDao,
            GeminiAiService aiService,
            SupabaseStorageService storageService
    ) {
        LoginDialog loginDialog = new LoginDialog(null, userDao, databaseManager.getDisplayTarget());
        User authenticated = loginDialog.authenticate();
        if (authenticated == null) {
            return;
        }
        MainFrame frame = new MainFrame(
                authenticated,
                leadDao,
                userDao,
                logDao,
                attachmentDao,
                aiService,
                storageService,
                databaseManager,
                () -> SwingUtilities.invokeLater(
                        () -> openLoginAndMainFrame(
                                databaseManager, userDao, leadDao, logDao, attachmentDao, aiService, storageService
                        )
                )
        );
        frame.setVisible(true);
    }

    /**
     * Menampilkan panduan ramah bila {@code config.properties} belum ada atau masih memakai placeholder
     * sehingga aplikasi tidak crash dengan stack trace mentah.
     */
    private static void reportMissingConfig(ConfigLoader configLoader) {
        String msg = """
                Berkas konfigurasi kredensial Supabase PostgreSQL (config.properties) belum tersedia atau masih berisi placeholder.

                Langkah penyiapan:
                1. Salin config.example.properties menjadi config.properties di direktori aplikasi.
                2. Isi DB_URL (sslmode=require&prepareThreshold=0), DB_USER, DB_PASS, GEMINI_API_KEY, serta opsional supabase.url & supabase.key untuk fitur Foto Bukti.
                3. Jalankan ulang aplikasi java -jar target/teknotama-crm.jar.
                """;
        System.out.println(msg);
        System.out.println("Lokasi berkas yang dicari: " + configLoader.getConfigFile().toAbsolutePath());

        if (!GraphicsEnvironment.isHeadless()) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                    null,
                    msg + "\nLokasi yang dicari:\n" + configLoader.getConfigFile().toAbsolutePath(),
                    "Konfigurasi config.properties Diperlukan",
                    JOptionPane.INFORMATION_MESSAGE
            ));
        }
    }

    /**
     * Melokalisasi tombol bawaan {@link JOptionPane} ke Bahasa Indonesia dan memasang tema {@link FlatLightLaf}
     * dengan fallback bertingkat ke Nimbus lalu CrossPlatformLookAndFeel agar seragam di Windows, Linux, dan macOS.
     */
    private static void initLookAndFeel() {
        UIManager.put("OptionPane.yesButtonText", "Ya");
        UIManager.put("OptionPane.noButtonText", "Tidak");
        UIManager.put("OptionPane.cancelButtonText", "Batal");
        UIManager.put("OptionPane.okButtonText", "OK");

        try {
            FlatLightLaf.setup();
        } catch (Throwable ex) {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        return;
                    }
                }
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // Gunakan LookAndFeel default JVM jika fallback gagal
            }
        }
    }
}
