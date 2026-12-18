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
 * Dialog autentikasi multi-user Tim Marketing PT Teknotama Prakarsa Mulia
 * (Pengguna A &amp; Pengguna B) terhadap tabel {@code users} di Supabase PostgreSQL secara asinkron (SRS.TCRM.01-002).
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
        super(owner, "Masuk — Teknotama B2B CRM (v2.0 Multi-User)", true);
        this.userDao = userDao;
        this.dbSummary = dbSummary != null ? dbSummary : "Supabase PostgreSQL";
        initUi();
    }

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
        char[] passwordChars = passwordField.getPassword();
        String password = new String(passwordChars);

        if (username.isEmpty() || password.isEmpty()) {
            feedbackLabel.setForeground(new Color(0xB9, 0x1C, 0x1C));
            feedbackLabel.setText("Username dan kata sandi wajib diisi.");
            return;
        }

        setLoadingState(true, "Memverifikasi kredensial ke Supabase Cloud...");

        SwingWorker<LoginResult, Void> worker = new SwingWorker<>() {
            @Override
            protected LoginResult doInBackground() throws Exception {
                Optional<User> userOpt = userDao.findByUsername(username);
                if (userOpt.isEmpty()) {
                    return LoginResult.failed("Username tidak ditemukan.");
                }
                User user = userOpt.get();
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
