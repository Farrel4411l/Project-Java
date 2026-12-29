package com.teknotama.crm.ui;

import com.teknotama.crm.dao.UserDao;
import com.teknotama.crm.model.User;
import com.teknotama.crm.service.PasswordHasher;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JProgressBar;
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
import java.util.Optional;
import java.util.concurrent.ExecutionException;

/**
 * <h2>Dialog Autentikasi Multi-User Tim Marketing ({@code UC-01})</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 1 — Presentation / Swing UI ({@code com.teknotama.crm.ui}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-001} (login Pengguna A &amp; B), {@code NFR.TCRM.01-002} (bebas koordinat absolut).</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-002} (verifikasi username &amp; password hash ke tabel {@code users}).</li>
 *     <li><b>Traceability SDD:</b> Section 5.2.1.1 ({@code LoginDialog}), Section 7.1 (Layout Manager), Section 7.2 (Alur Navigasi).</li>
 *     <li><b>Sintaks &amp; Konsep Java Swing Kunci:</b>
 *         <ul>
 *             <li>{@code super(owner, ..., true)}: {@link JDialog} bersifat <i>modal</i> sehingga pemanggil
 *                 ({@code authenticate()}) memblokir sampai pengguna selesai login atau menutup dialog.</li>
 *             <li>Kombinasi {@link BorderLayout}, {@link BoxLayout}, {@link GridBagLayout}, dan {@link FlowLayout}
 *                 (100% Layout Manager tanpa koordinat absolut).</li>
 *             <li>{@link JPasswordField#getPassword()} mengembalikan {@code char[]} (lebih aman dari {@code String}
 *                 karena tidak masuk String Pool JVM).</li>
 *             <li>{@link SwingWorker} memanggil {@code userDao.findByUsername} + {@code PasswordHasher.verify}
 *                 di background agar animasi {@code JProgressBar} tidak macet.</li>
 *             <li>{@code getRootPane().setDefaultButton(loginButton)} membuat tombol Enter langsung menekan Masuk.</li>
 *         </ul>
 *     </li>
 * </ul>
 */
public class LoginDialog extends JDialog {

    private final UserDao userDao;
    private final String dbSummary;

    private final JTextField usernameField = new JTextField(22);
    private final JPasswordField passwordField = new JPasswordField(22);
    private final JLabel feedbackLabel = new JLabel(" ");
    private final JProgressBar progressBar = new JProgressBar();
    private final JButton loginButton = new JButton("Masuk");
    private final JButton cancelButton = new JButton("Keluar");

    private User authenticatedUser;

    public LoginDialog(JFrame owner, UserDao userDao, String dbSummary) {
        super(owner, "Masuk — Teknotama B2B CRM (v2.1 Multi-User)", true);
        this.userDao = userDao;
        this.dbSummary = dbSummary != null ? dbSummary : "Supabase PostgreSQL";
        initUi();
    }

    /** Menampilkan dialog login modal dan mengembalikan objek {@link User} terautentikasi (atau {@code null} bila dibatalkan). */
    public User authenticate() {
        setVisible(true);
        return authenticatedUser;
    }

    private void initUi() {
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setResizable(false);
        setMinimumSize(new Dimension(440, 290));

        JPanel root = new JPanel(new BorderLayout(10, 12));
        root.setBorder(BorderFactory.createEmptyBorder(16, 20, 14, 20));
        setContentPane(root);

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Teknotama B2B CRM — Login Tim Marketing");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        JLabel subtitle = new JLabel("Basis Data Cloud: " + dbSummary);
        subtitle.setForeground(new Color(0x47, 0x55, 0x69));
        subtitle.setFont(subtitle.getFont().deriveFont(12f));
        headerPanel.add(title);
        headerPanel.add(subtitle);
        root.add(headerPanel, BorderLayout.NORTH);

        // GridBagLayout mengatur label & input dalam grid fleksibel dengan GridBagConstraints.
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Username:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        usernameField.setToolTipText("Masukkan username anggota Tim Marketing (misal: bram atau marketing_b)");
        formPanel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Kata Sandi:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        feedbackLabel.setForeground(new Color(0xB9, 0x1C, 0x1C));
        feedbackLabel.setFont(feedbackLabel.getFont().deriveFont(11.5f));
        formPanel.add(feedbackLabel, gbc);

        gbc.gridy = 3;
        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);
        formPanel.add(progressBar, gbc);

        root.add(formPanel, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        loginButton.setFont(loginButton.getFont().deriveFont(Font.BOLD));
        loginButton.addActionListener(e -> onLoginClick());
        cancelButton.addActionListener(e -> {
            authenticatedUser = null;
            dispose();
        });
        footer.add(cancelButton);
        footer.add(loginButton);
        root.add(footer, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(loginButton);
        pack();
        setLocationRelativeTo(getOwner());
    }

    private void onLoginClick() {
        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        // Keamanan Swing: getPassword() mengembalikan char[] (bukan String langsung) agar jejak sandi tidak menumpuk di String Pool.
        char[] passwordChars = passwordField.getPassword();
        String password = new String(passwordChars);
        java.util.Arrays.fill(passwordChars, '\0'); // Segera nol-kan buffer array karakter sandi dari memori!

        if (username.isEmpty() || password.isEmpty()) {
            feedbackLabel.setForeground(new Color(0xB9, 0x1C, 0x1C));
            feedbackLabel.setText("Username dan kata sandi wajib diisi.");
            return;
        }

        setLoadingState(true, "Memverifikasi kredensial ke Supabase Cloud...");

        // Jalankan kueri JDBC & PBKDF2 hash check di luar EDT lewat SwingWorker agar jendela login & progress bar tetap responsif.
        SwingWorker<LoginResult, Void> worker = new SwingWorker<>() {
            @Override
            protected LoginResult doInBackground() throws Exception {
                // 1. Cari user berdasarkan username secara case-insensitive (LOWER(username) = LOWER(?)) di Supabase.
                Optional<User> userOpt = userDao.findByUsername(username);
                if (userOpt.isEmpty()) {
                    return LoginResult.failed("Username tidak ditemukan.");
                }
                User user = userOpt.get();
                // 2. Cocokkan sandi dengan PBKDF2-HMAC-SHA256 (65.536 iterasi + salt unik) secara constant-time.
                if (!PasswordHasher.verify(password, user.getPasswordHash())) {
                    return LoginResult.failed("Kata sandi salah.");
                }
                return LoginResult.success(user);
            }

            @Override
            protected void done() {
                setLoadingState(false, null);
                try {
                    LoginResult result = get();
                    if (result.user != null) {
                        authenticatedUser = result.user;
                        dispose();
                    } else {
                        feedbackLabel.setForeground(new Color(0xB9, 0x1C, 0x1C));
                        feedbackLabel.setText(result.errorMessage);
                        passwordField.setText("");
                        passwordField.requestFocusInWindow();
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    feedbackLabel.setForeground(new Color(0xB9, 0x1C, 0x1C));
                    feedbackLabel.setText("Proses masuk dibatalkan.");
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    feedbackLabel.setForeground(new Color(0xB9, 0x1C, 0x1C));
                    feedbackLabel.setText("Gagal terhubung ke database: " + cause.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void setLoadingState(boolean loading, String statusText) {
        loginButton.setEnabled(!loading);
        cancelButton.setEnabled(!loading);
        usernameField.setEnabled(!loading);
        passwordField.setEnabled(!loading);
        progressBar.setVisible(loading);
        if (statusText != null) {
            feedbackLabel.setForeground(new Color(0x1D, 0x4E, 0xD8));
            feedbackLabel.setText(statusText);
        }
    }

    private record LoginResult(User user, String errorMessage) {
        static LoginResult success(User u) {
            return new LoginResult(u, null);
        }

        static LoginResult failed(String msg) {
            return new LoginResult(null, msg);
        }
    }
}
