package com.teknotama.crm;

import com.formdev.flatlaf.FlatLightLaf;
import com.teknotama.crm.config.DatabaseManager;
import com.teknotama.crm.dao.LeadDao;
import com.teknotama.crm.dao.SqliteLeadDao;
import com.teknotama.crm.ui.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.sql.SQLException;

/**
 * Titik masuk utama aplikasi desktop Pencatatan Prospek B2B & Jadwal Follow-Up
 * PT Teknotama Prakarsa Mulia.
 */
public final class App {

    private App() {
    }

    public static void main(String[] args) {
        initLookAndFeel();

        DatabaseManager databaseManager = new DatabaseManager();
        try {
            databaseManager.initialize();
        } catch (SQLException ex) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                    null,
                    "Gagal menginisialisasi basis data SQLite:\n" + ex.getMessage(),
                    "Kesalahan Inisialisasi",
                    JOptionPane.ERROR_MESSAGE
            ));
            return;
        }

        LeadDao leadDao = new SqliteLeadDao(databaseManager);
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(leadDao, databaseManager);
            frame.setVisible(true);
        });
    }

    private static void initLookAndFeel() {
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
