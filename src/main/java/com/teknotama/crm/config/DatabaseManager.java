package com.teknotama.crm.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;

/**
 * Mengelola koneksi SQLite lintas platform dengan jalur relatif {@code data/teknotama_crm.db}
 * serta menginisialisasi tabel secara otomatis dari {@code data/schema.sql} dan melakukan migrasi aman.
 */
public class DatabaseManager {
    public static final Path DEFAULT_DB_PATH = Paths.get("data", "teknotama_crm.db");
    public static final Path DEFAULT_SCHEMA_PATH = Paths.get("data", "schema.sql");

    private final Path dbPath;
    private final Path schemaPath;

    public DatabaseManager() {
        this(DEFAULT_DB_PATH, DEFAULT_SCHEMA_PATH);
    }

    public DatabaseManager(Path dbPath) {
        this(dbPath, DEFAULT_SCHEMA_PATH);
    }

    public DatabaseManager(Path dbPath, Path schemaPath) {
        this.dbPath = dbPath;
        this.schemaPath = schemaPath;
    }

    public Path getDbPath() {
        return dbPath;
    }

    /**
     * Memastikan direktori database tersedia, mengeksekusi skema DDL awal secara idempoten,
     * serta memigrasikan kolom/label lama secara aman jika basis data sudah ada.
     */
    public void initialize() throws SQLException {
        Path parent = dbPath.toAbsolutePath().getParent();
        if (parent != null) {
            try {
                Files.createDirectories(parent);
            } catch (IOException ex) {
                throw new SQLException("Gagal membuat direktori basis data: " + parent, ex);
            }
        }

        String schemaSql = loadSchemaSql();
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            for (String statement : schemaSql.split(";")) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }
            migrateColumnsIfNeeded(conn);
        }
    }

    private void migrateColumnsIfNeeded(Connection conn) throws SQLException {
        Set<String> existingColumns = new HashSet<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("PRAGMA table_info(leads)")) {
            while (rs.next()) {
                existingColumns.add(rs.getString("name").toLowerCase());
            }
        }
        try (Statement alterStmt = conn.createStatement()) {
            if (!existingColumns.contains("blocker_reason")) {
                alterStmt.execute("ALTER TABLE leads ADD COLUMN blocker_reason TEXT");
            }
            if (!existingColumns.contains("doc_status")) {
                alterStmt.execute(
                        "ALTER TABLE leads ADD COLUMN doc_status TEXT NOT NULL DEFAULT 'Belum Ada Pekerjaan Lapangan'"
                );
            }
            // Normalisasi label lama menuju label resmi P11_SRS v1.1 / P11_SDD
            alterStmt.executeUpdate(
                    "UPDATE leads SET doc_status = 'Menunggu Dokumentasi' "
                            + "WHERE doc_status = 'Menunggu Dokumentasi Lapangan'"
            );
            alterStmt.executeUpdate(
                    "UPDATE leads SET doc_status = 'Dokumentasi Lengkap / Siap Tagih' "
                            + "WHERE doc_status = 'Dokumentasi Lengkap - Siap Tagih'"
            );
        }
    }

    /**
     * Membuka koneksi JDBC ke berkas SQLite lokal.
     */
    public Connection getConnection() throws SQLException {
        String jdbcUrl = "jdbc:sqlite:" + dbPath.toAbsolutePath();
        return DriverManager.getConnection(jdbcUrl);
    }

    private String loadSchemaSql() throws SQLException {
        if (schemaPath != null && Files.exists(schemaPath)) {
            try {
                return Files.readString(schemaPath, StandardCharsets.UTF_8);
            } catch (IOException ex) {
                throw new SQLException("Gagal membaca berkas skema: " + schemaPath, ex);
            }
        }
        try (InputStream in = DatabaseManager.class.getResourceAsStream("/schema.sql")) {
            if (in == null) {
                throw new SQLException("Berkas schema.sql tidak ditemukan di folder data/ maupun classpath.");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new SQLException("Gagal memuat resource /schema.sql dari JAR.", ex);
        }
    }
}
