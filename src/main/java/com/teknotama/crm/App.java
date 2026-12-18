package com.teknotama.crm;

import com.formdev.flatlaf.FlatLightLaf;
import com.teknotama.crm.config.ConfigLoader;
import com.teknotama.crm.config.DatabaseManager;
import com.teknotama.crm.dao.FollowupLogDao;
import com.teknotama.crm.dao.LeadDao;
import com.teknotama.crm.dao.PostgresFollowupLogDao;
import com.teknotama.crm.dao.PostgresLeadDao;
import com.teknotama.crm.dao.PostgresUserDao;
import com.teknotama.crm.dao.UserDao;
import com.teknotama.crm.model.User;
import com.teknotama.crm.service.GeminiAiService;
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
 * Titik masuk utama Teknotama B2B CRM (TCRM) Versi 2.0
 * (Java 17+ Swing FlatLaf + Supabase PostgreSQL 3NF + 2 Fitur Gemini AI).
 */
public final class App {

    private App() {
    }

    public static void main(String[] args) {
        initLookAndFeel();

        ConfigLoader configLoader = ConfigLoader.loadDefault();
        if (!configLoader.hasDatabaseConfig()) {
            reportMissingConfig(configLoader);
            return;
        }

        DatabaseManager databaseManager = new DatabaseManager(configLoader);
        UserDao userDao = new PostgresUserDao(databaseManager);
        LeadDao leadDao = new PostgresLeadDao(databaseManager);
        FollowupLogDao logDao = new PostgresFollowupLogDao(databaseManager);
        GeminiAiService aiService = new GeminiAiService(configLoader);

        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("Teknotama B2B CRM (TCRM) v2.0 siap dengan target: " + databaseManager.getDisplayTarget());
            return;
        }

        SwingUtilities.invokeLater(() -> initializeAndLaunch(databaseManager, userDao, leadDao, logDao, aiService));
    }

    private static void initializeAndLaunch(
            DatabaseManager databaseManager,
            UserDao userDao,
            LeadDao leadDao,
            FollowupLogDao logDao,
            GeminiAiService aiService
    ) {
        JDialog connectingDialog = new JDialog((java.awt.Frame) null, "Menghubungkan ke Supabase Cloud...", false);
        connectingDialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        panel.setPreferredSize(new Dimension(380, 95));
        panel.add(new JLabel("Menyiapkan koneksi & skema 3NF Supabase PostgreSQL..."), BorderLayout.NORTH);
        JProgressBar bar = new JProgressBar();
        bar.setIndeterminate(true);
        panel.add(bar, BorderLayout.CENTER);
        connectingDialog.setContentPane(panel);
        connectingDialog.pack();
        connectingDialog.setLocationRelativeTo(null);
        connectingDialog.setVisible(true);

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
                    get();
                    openLoginAndMainFrame(databaseManager, userDao, leadDao, logDao, aiService);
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

    private static void openLoginAndMainFrame(
            DatabaseManager databaseManager,
            UserDao userDao,
            LeadDao leadDao,
            FollowupLogDao logDao,
            GeminiAiService aiService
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
                aiService,
                databaseManager,
                () -> SwingUtilities.invokeLater(
                        () -> openLoginAndMainFrame(databaseManager, userDao, leadDao, logDao, aiService)
                )
        );
        frame.setVisible(true);
    }

    private static void reportMissingConfig(ConfigLoader configLoader) {
        String msg = """
                Berkas konfigurasi kredensial Supabase PostgreSQL (config.properties) belum tersedia atau masih berisi placeholder.

                Langkah penyiapan:
                1. Salin config.example.properties menjadi config.properties di direktori aplikasi.
                2. Isi DB_URL (sslmode=require&prepareThreshold=0), DB_USER, DB_PASS, dan GEMINI_API_KEY.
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
