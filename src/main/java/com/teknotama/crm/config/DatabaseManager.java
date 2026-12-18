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
 * Mengelola koneksi JDBC PostgreSQL Cloud (Supabase) terenkripsi SSL menggunakan {@link ConfigLoader},
 * serta mengeksekusi DDL skema relasional 3NF ({@code data/schema_postgres.sql}) secara idempoten.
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
     * Mengeksekusi skema DDL {@code schema_postgres.sql} (3 tabel: users, leads, followup_logs + indeks)
     * secara idempoten pada basis data tujuan.
     */
    public void initializeSchema() throws SQLException {
        String schemaSql = loadSchemaSql();
        String cleanedSql = stripSqlComments(schemaSql);
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            for (String statement : cleanedSql.split(";")) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }
        }
    }

    /**
     * Alias kompatibilitas untuk {@link #initializeSchema()}.
     */
    public void initialize() throws SQLException {
        initializeSchema();
    }

    /**
     * Membuka koneksi JDBC ke basis data PostgreSQL (Supabase Cloud atau H2 PostgreSQL mode saat pengujian).
     */
    public Connection getConnection() throws SQLException {
        String jdbcUrl = configLoader.getDbUrl();
        if (jdbcUrl == null || jdbcUrl.isBlank()) {
            throw new SQLException("DB_URL belum dikonfigurasi pada config.properties.");
        }
        Properties props = new Properties();
        if (!configLoader.getDbUser().isEmpty()) {
            props.setProperty("user", configLoader.getDbUser());
        }
        if (!configLoader.getDbPass().isEmpty()) {
            props.setProperty("password", configLoader.getDbPass());
        }
        if (jdbcUrl.startsWith("jdbc:postgresql:")) {
            if (!jdbcUrl.contains("connectTimeout=")) {
                props.setProperty("connectTimeout", "10");
            }
            if (!jdbcUrl.contains("socketTimeout=")) {
                props.setProperty("socketTimeout", "15");
            }
        }
        return DriverManager.getConnection(jdbcUrl, props);
    }

    /**
     * Menguji apakah koneksi basis data aktif dan responsif.
     */
    public boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && conn.isValid(5);
        } catch (SQLException ex) {
            return false;
        }
    }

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
