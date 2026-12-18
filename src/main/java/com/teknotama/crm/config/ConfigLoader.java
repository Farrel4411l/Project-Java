package com.teknotama.crm.config;

import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.Properties;

/**
 * Memuat konfigurasi eksternal aplikasi (URL Supabase PostgreSQL, kredensial DB, dan Gemini API Key)
 * dari berkas {@code config.properties} di direktori kerja saat ini dengan fallback environment variable.
 * Berkas {@code config.properties} dikecualikan dari Git agar kredensial tidak bocor ke repositori publik.
 */
public class ConfigLoader {

    public static final Path DEFAULT_CONFIG_PATH = Paths.get("config.properties");
    public static final String DEFAULT_GEMINI_MODEL = "gemini-3.5-flash-lite";

    private final Path configFile;
    private final String dbUrl;
    private final String dbUser;
    private final String dbPass;
    private final String geminiApiKey;
    private final String geminiModel;

    public ConfigLoader(Path configFile) {
        this.configFile = configFile;
        Properties props = loadProperties(configFile);
        this.dbUrl = resolveValue(props, "DB_URL", "TCRM_DB_URL", "");
        this.dbUser = resolveValue(props, "DB_USER", "TCRM_DB_USER", "");
        this.dbPass = resolveValue(props, "DB_PASS", "TCRM_DB_PASS", "");
        this.geminiApiKey = resolveValue(props, "GEMINI_API_KEY", "GEMINI_API_KEY", "");
        this.geminiModel = resolveValue(props, "GEMINI_MODEL", "GEMINI_MODEL", DEFAULT_GEMINI_MODEL);
    }

    public ConfigLoader(String dbUrl, String dbUser, String dbPass, String geminiApiKey, String geminiModel) {
        this.configFile = DEFAULT_CONFIG_PATH;
        this.dbUrl = safeTrim(dbUrl);
        this.dbUser = safeTrim(dbUser);
        this.dbPass = dbPass == null ? "" : dbPass;
        this.geminiApiKey = safeTrim(geminiApiKey);
        String model = safeTrim(geminiModel);
        this.geminiModel = model.isEmpty() ? DEFAULT_GEMINI_MODEL : model;
    }

    public static ConfigLoader loadDefault() {
        return new ConfigLoader(DEFAULT_CONFIG_PATH);
    }

    public Path getConfigFile() {
        return configFile;
    }

    public boolean hasConfigFile() {
        return configFile != null && Files.isRegularFile(configFile);
    }

    public boolean hasDatabaseConfig() {
        if (dbUrl.isEmpty() || dbUrl.contains("YOUR_PROJECT_REF") || dbUrl.contains("YOUR_")) {
            return false;
        }
        if (dbUrl.startsWith("jdbc:h2:")) {
            return true;
        }
        return !dbUser.isEmpty()
                && !dbUser.contains("YOUR_")
                && !dbPass.isBlank()
                && !dbPass.contains("YOUR_");
    }

    public String getDbUrl() {
        return dbUrl;
    }

    public String getDbUser() {
        return dbUser;
    }

    public String getDbPass() {
        return dbPass;
    }

    public Optional<String> getGeminiApiKey() {
        if (geminiApiKey.isEmpty() || geminiApiKey.startsWith("YOUR_")) {
            return Optional.empty();
        }
        return Optional.of(geminiApiKey);
    }

    public String getGeminiModel() {
        return geminiModel.isEmpty() ? DEFAULT_GEMINI_MODEL : geminiModel;
    }

    /**
     * Menghasilkan ringkasan target basis data yang aman ditampilkan pada status bar UI tanpa membocorkan kredensial.
     */
    public String getMaskedDbSummary() {
        if (dbUrl.isEmpty()) {
            return "Belum terkonfigurasi";
        }
        if (dbUrl.startsWith("jdbc:h2:mem:")) {
            return "H2 PostgreSQL Mode (In-Memory Test)";
        }
        if (dbUrl.startsWith("jdbc:postgresql://")) {
            try {
                String clean = dbUrl.substring("jdbc:".length());
                URI uri = URI.create(clean);
                String host = uri.getHost() != null ? uri.getHost() : "postgresql";
                int port = uri.getPort();
                return "Supabase PostgreSQL (" + host + (port > 0 ? ":" + port : "") + ")";
            } catch (Exception ex) {
                return "Supabase PostgreSQL Cloud (SSL)";
            }
        }
        return "PostgreSQL JDBC";
    }

    private static Properties loadProperties(Path path) {
        Properties props = new Properties();
        if (path != null && Files.isRegularFile(path)) {
            try (InputStreamReader reader = new InputStreamReader(Files.newInputStream(path), StandardCharsets.UTF_8)) {
                props.load(reader);
            } catch (IOException ex) {
                throw new IllegalStateException("Gagal membaca berkas konfigurasi " + path + ": " + ex.getMessage(), ex);
            }
        }
        return props;
    }

    private static String resolveValue(Properties props, String propKey, String envKey, String defaultVal) {
        String val = props.getProperty(propKey);
        if (val == null || val.isBlank()) {
            val = System.getenv(envKey);
        }
        if (val == null || val.isBlank()) {
            return defaultVal;
        }
        return "DB_PASS".equals(propKey) ? val : val.trim();
    }

    private static String safeTrim(String val) {
        return val == null ? "" : val.trim();
    }
}
