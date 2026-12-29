package com.teknotama.crm.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * <h2>Manajer Koneksi JDBC SSL &amp; Inisialisasi Skema 3NF Supabase PostgreSQL</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 4 — Database Connectivity ({@code com.teknotama.crm.config}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-001}, {@code NFR.TCRM.01-001} (SSL &amp; integritas skema), {@code NFR.TCRM.01-003}.</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-001} (siapkan 4 tabel secara idempoten), Bagian 3.3 &amp; 3.4 (JDBC SSL).</li>
 *     <li><b>Traceability SDD:</b> Section 3 (Layer 4), Section 4 (4 tabel 3NF), Section 5.2.4, Section 6.1, Section 8.1.</li>
 *     <li><b>Sintaks &amp; Konsep Java Kunci:</b>
 *         {@code DriverManager.getConnection(jdbcUrl, props)} untuk membuka sesi koneksi JDBC PostgreSQL/H2,
 *         {@code Class.getResourceAsStream("/schema_postgres.sql")} sebagai fallback saat berjalan dari fat JAR,
 *         {@code try-with-resources} untuk menutup {@link Connection} &amp; {@link Statement} otomatis,
 *         serta eksekusi batch per statemen SQL hasil {@code split(";")}.</li>
 * </ul>
 */
public class DatabaseManager {

    public static final Path DEFAULT_SCHEMA_PATH = Paths.get("data", "schema_postgres.sql");
    public static final String CLASSPATH_SCHEMA_RESOURCE = "/schema_postgres.sql";

    private final ConfigLoader configLoader;
    private final Path schemaPath;

    public DatabaseManager(ConfigLoader configLoader) {
        this(configLoader, DEFAULT_SCHEMA_PATH);
    }

    public DatabaseManager(ConfigLoader configLoader, Path schemaPath) {
        if (configLoader == null) {
            throw new IllegalArgumentException("ConfigLoader tidak boleh null.");
        }
        this.configLoader = configLoader;
        this.schemaPath = schemaPath;
    }

    /** Konstruktor ringkas untuk skenario pengujian JUnit 5 dengan URL H2 in-memory langsung. */
    public DatabaseManager(String jdbcUrl, String dbUser, String dbPass, Path schemaPath) {
        this(new ConfigLoader(jdbcUrl, dbUser, dbPass, "", ConfigLoader.DEFAULT_GEMINI_MODEL), schemaPath);
    }

    public ConfigLoader getConfigLoader() {
        return configLoader;
    }

    public String getDisplayTarget() {
        return configLoader.getMaskedDbSummary();
    }

    /**
     * Mengeksekusi skema DDL {@code schema_postgres.sql} (4 tabel 3NF: {@code users}, {@code leads},
     * {@code followup_logs}, {@code lead_attachments} + 5 indeks) secara idempoten ({@code CREATE ... IF NOT EXISTS}).
     * <p>
     * Apabila keempat tabel inti sudah tersedia dan dapat diakses (misalnya saat dijalankan oleh paket installer
     * end-user menggunakan akun PostgreSQL <i>Least-Privilege</i> {@code tcrm_app_client} tanpa hak DDL {@code CREATE}
     * pada {@code schema public}), metode ini otomatis melewati eksekusi DDL dalam satu pemeriksaan cepat.
     *
     * @throws SQLException apabila koneksi gagal atau sintaks DDL ditolak basis data yang masih kosong
     */
    public void initializeSchema() throws SQLException {
        // try-with-resources menjamin koneksi & statement selalu ditutup walau terjadi error di tengah eksekusi.
        try (Connection conn = getConnection()) {
            if (areCoreTablesReady(conn)) {
                return;
            }
            String schemaSql = loadSchemaSql();
            String cleanedSql = stripSqlComments(schemaSql);
            try (Statement stmt = conn.createStatement()) {
                for (String statement : cleanedSql.split(";")) {
                    String trimmed = statement.trim();
                    if (!trimmed.isEmpty()) {
                        stmt.execute(trimmed);
                    }
                }
            }
        }
    }

    /**
     * Memeriksa dalam satu query ringan apakah keempat tabel 3NF sudah terbentuk dan dapat dibaca oleh role aktif.
     */
    private boolean areCoreTablesReady(Connection conn) {
        String probeSql = "SELECT "
                + "(SELECT COUNT(*) FROM users WHERE 1 = 0) + "
                + "(SELECT COUNT(*) FROM leads WHERE 1 = 0) + "
                + "(SELECT COUNT(*) FROM followup_logs WHERE 1 = 0) + "
                + "(SELECT COUNT(*) FROM lead_attachments WHERE 1 = 0)";
        try (Statement probe = conn.createStatement()) {
            probe.executeQuery(probeSql).close();
            return true;
        } catch (SQLException ex) {
            return false;
        }
    }

    /**
     * Alias kompatibilitas untuk {@link #initializeSchema()}.
     */
    public void initialize() throws SQLException {
        initializeSchema();
    }

    /**
     * Membuka koneksi JDBC ke basis data PostgreSQL (Supabase Cloud SSL atau H2 PostgreSQL Mode saat testing).
     * Properti {@code connectTimeout}, {@code socketTimeout}, dan {@code prepareThreshold=0} disuntikkan otomatis
     * oleh {@link #buildConnectionProperties(String)} untuk keandalan PgBouncer Pooler port 6543.
     */
    public Connection getConnection() throws SQLException {
        String jdbcUrl = configLoader.getDbUrl();
        if (jdbcUrl == null || jdbcUrl.isBlank()) {
            throw new SQLException("DB_URL belum dikonfigurasi pada config.properties.");
        }
        return DriverManager.getConnection(jdbcUrl, buildConnectionProperties(jdbcUrl));
    }

    /**
     * Merakit {@link Properties} koneksi JDBC termasuk {@code prepareThreshold=0}, {@code connectTimeout=10},
     * dan {@code socketTimeout=15} secara otomatis untuk URL PostgreSQL apabila belum dicantumkan pada URL.
     */
    public Properties buildConnectionProperties(String jdbcUrl) {
        Properties props = new Properties();
        if (!configLoader.getDbUser().isEmpty()) {
            props.setProperty("user", configLoader.getDbUser());
        }
        if (!configLoader.getDbPass().isEmpty()) {
            props.setProperty("password", configLoader.getDbPass());
        }
        if (jdbcUrl != null && jdbcUrl.startsWith("jdbc:postgresql:")) {
            if (!jdbcUrl.contains("connectTimeout=")) {
                props.setProperty("connectTimeout", "10");
            }
            if (!jdbcUrl.contains("socketTimeout=")) {
                props.setProperty("socketTimeout", "15");
            }
            if (!jdbcUrl.contains("prepareThreshold=")) {
                props.setProperty("prepareThreshold", "0");
            }
        }
        return props;
    }

    /**
     * Menguji apakah koneksi JDBC aktif dan merespons validasi dalam 5 detik.
     */
    public boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && conn.isValid(5);
        } catch (SQLException ex) {
            return false;
        }
    }

    // Prioritas membaca file eksternal data/schema_postgres.sql; jika JAR dijalankan dari folder terpisah,
    // otomatis fallback membaca resource /schema_postgres.sql yang ikut dibundel di dalam fat JAR.
    private String loadSchemaSql() throws SQLException {
        if (schemaPath != null && Files.exists(schemaPath)) {
            try {
                return Files.readString(schemaPath, StandardCharsets.UTF_8);
            } catch (IOException ex) {
                throw new SQLException("Gagal membaca berkas skema: " + schemaPath, ex);
            }
        }
        try (InputStream in = DatabaseManager.class.getResourceAsStream(CLASSPATH_SCHEMA_RESOURCE)) {
            if (in == null) {
                throw new SQLException("Berkas schema_postgres.sql tidak ditemukan di data/ maupun classpath.");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new SQLException("Gagal memuat resource " + CLASSPATH_SCHEMA_RESOURCE + " dari JAR.", ex);
        }
    }

    // Menghapus baris komentar "--" sebelum memecah statement dengan ";" agar komentar yang berisi ";" aman.
    private static String stripSqlComments(String sql) {
        StringBuilder sb = new StringBuilder();
        for (String line : sql.split("\\R")) {
            String trimmed = line.trim();
            if (!trimmed.startsWith("--")) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }
}
