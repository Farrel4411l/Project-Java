package com.teknotama.crm.dao;

import com.teknotama.crm.config.DatabaseManager;
import com.teknotama.crm.model.User;
import com.teknotama.crm.service.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * <h2>Implementasi PostgreSQL DAO Pengguna ({@code users})</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 3 — Data Access Implementation ({@code com.teknotama.crm.dao}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-001}, {@code NFR.TCRM.01-001} (100% {@code PreparedStatement} &amp; password hash), {@code NFR.TCRM.01-004}.</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-002}, {@code SRS.TCRM.01-005}, {@code UC-01}.</li>
 *     <li><b>Traceability SDD:</b> Section 4.1, Section 5.2.3.2, Section 8.1 (kompatibel PostgreSQL 15+ &amp; H2 {@code MODE=PostgreSQL}).</li>
 *     <li><b>Sintaks &amp; Konsep Java Kunci:</b>
 *         {@code PreparedStatement} dengan parameter {@code ?} (anti SQL injection),
 *         {@code LOWER(username) = LOWER(?)} agar login tidak sensitif huruf besar/kecil,
 *         {@code conn.prepareStatement(sql, new String[]{"id"})} untuk mengambil generated PK via {@code RETURNING id},
 *         serta {@code PasswordHasher.hash(...)} saat seeding awal agar tidak ada password plaintext di DB.</li>
 * </ul>
 */
public class PostgresUserDao implements UserDao {

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final DatabaseManager databaseManager;

    public PostgresUserDao(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    @Override
    public Optional<User> findByUsername(String username) throws SQLException {
        if (username == null || username.isBlank()) {
            return Optional.empty();
        }
        // Java 17 Text Block (""") menjaga kueri SQL multi-baris tetap bersih & mudah dibaca.
        String sql = """
                SELECT id, username, full_name, email, password_hash, role, created_at
                FROM users
                WHERE LOWER(username) = LOWER(?)
                """;
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Parameter placeholder ke-1 diisi lewat setString -> bebas risiko SQL injection.
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public Optional<User> findById(long id) throws SQLException {
        String sql = """
                SELECT id, username, full_name, email, password_hash, role, created_at
                FROM users
                WHERE id = ?
                """;
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<User> findAllUsers() throws SQLException {
        String sql = """
                SELECT id, username, full_name, email, password_hash, role, created_at
                FROM users
                ORDER BY id ASC
                """;
        List<User> users = new ArrayList<>();
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(mapRow(rs));
            }
        }
        return users;
    }

    @Override
    public User insert(User user) throws SQLException {
        String sql = """
                INSERT INTO users (username, full_name, email, password_hash, role, created_at)
                VALUES (?, ?, ?, ?, ?, NOW())
                """;
        // new String[]{"id"} memberi tahu PostgreSQL JDBC & H2 untuk mengembalikan kolom SERIAL id hasil insert.
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, new String[]{"id"})) {
            ps.setString(1, user.getUsername().trim());
            ps.setString(2, user.getFullName().trim());
            ps.setString(3, user.getEmail().trim());
            ps.setString(4, user.getPasswordHash());
            ps.setString(5, (user.getRole() == null || user.getRole().isBlank()) ? "Marketing" : user.getRole().trim());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setId(keys.getLong(1));
                }
            }
        }
        return user;
    }

    @Override
    public void seedDefaultUsersIfEmpty() throws SQLException {
        // Cek apakah tabel users sudah terisi agar proses seeding bersifat idempoten (aman dipanggil berulang).
        try (Connection conn = databaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
            if (rs.next() && rs.getLong(1) > 0) {
                return;
            }
        }

        // Pengguna A (Pak Bram Bravo) & Pengguna B (Tim Marketing B) untuk skenario kolaborasi v2.0.
        User userA = new User();
        userA.setUsername("bram");
        userA.setFullName("Pak Bram Bravo");
        userA.setEmail("bram@teknotama.co.id");
        userA.setPasswordHash(PasswordHasher.hash("teknotama123"));
        userA.setRole("Marketing");
        insert(userA);

        User userB = new User();
        userB.setUsername("marketing_b");
        userB.setFullName("Tim Marketing B");
        userB.setEmail("marketing.b@teknotama.co.id");
        userB.setPasswordHash(PasswordHasher.hash("teknotama123"));
        userB.setRole("Marketing");
        insert(userB);
    }

    // RowMapper: mengonversi satu baris ResultSet SQL menjadi objek domain User.
    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(rs.getString("role"));
        Timestamp ts = rs.getTimestamp("created_at");
        user.setCreatedAt(ts != null ? ts.toLocalDateTime().format(TS_FMT) : rs.getString("created_at"));
        return user;
    }
}
