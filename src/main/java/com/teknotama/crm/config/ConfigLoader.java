package com.teknotama.crm.config;

import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.CodeSource;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;

/**
 * <h2>Pemuat Konfigurasi Eksternal ({@code config.properties})</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 4 — Configuration &amp; Security ({@code com.teknotama.crm.config}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-001}, {@code NFR.TCRM.01-001} (kredensial disimpan terpisah dari kode sumber &amp; dikecualikan di {@code .gitignore}).</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-001}, {@code SRS.TCRM.01-016}, Bagian 2.5 (Keamanan Kredensial), Bagian 5.3.</li>
 *     <li><b>Traceability SDD:</b> Section 3 (Layer 4), Section 5.2.4 ({@code ConfigLoader}), Section 8.1 &amp; 8.2.</li>
 *     <li><b>Sintaks &amp; Konsep Java Kunci:</b>
 *         {@code java.nio.file.Paths.get("config.properties")} (jalur relatif lintas OS Windows/Linux/macOS),
 *         {@code java.util.Properties} dengan {@code InputStreamReader(..., UTF_8)},
 *         fallback {@code System.getenv(...)}, tipe kembalian {@code Optional&lt;String&gt;} untuk mencegah {@code NullPointerException},
 *         serta parsing {@code URI.create} untuk menutupi password saat menampilkan ringkasan host di UI.</li>
 * </ul>
 */
public class ConfigLoader {

    public static final String CONFIG_FILE_NAME = "config.properties";
    public static final String USER_CONFIG_DIR_NAME = ".tcrm";
    public static final Path DEFAULT_CONFIG_PATH = Paths.get(CONFIG_FILE_NAME);
    public static final String DEFAULT_GEMINI_MODEL = "gemini-3.5-flash-lite";
    public static final String DEFAULT_SUPABASE_STORAGE_BUCKET = "lead-docs";

    private final Path configFile;
    private final String dbUrl;
    private final String dbUser;
    private final String dbPass;
    private final String geminiApiKey;
    private final String geminiModel;
    private final String supabaseUrl;
    private final String supabaseKey;
    private final String supabaseStorageBucket;

    /**
     * Memuat konfigurasi dari path berkas properti dengan fallback otomatis ke environment variable JVM.
     *
     * @param configFile path berkas {@code config.properties}
     */
    public ConfigLoader(Path configFile) {
        this.configFile = configFile;
        Properties props = loadProperties(configFile);
        this.dbUrl = resolveValue(props, "DB_URL", null, "TCRM_DB_URL", "");
        this.dbUser = resolveValue(props, "DB_USER", null, "TCRM_DB_USER", "");
        this.dbPass = resolveValue(props, "DB_PASS", null, "TCRM_DB_PASS", "");
        this.geminiApiKey = resolveValue(props, "GEMINI_API_KEY", null, "GEMINI_API_KEY", "");
        this.geminiModel = resolveValue(props, "GEMINI_MODEL", null, "GEMINI_MODEL", DEFAULT_GEMINI_MODEL);
        this.supabaseUrl = stripTrailingSlash(
                resolveValue(props, "supabase.url", "SUPABASE_URL", "SUPABASE_URL", "")
        );
        this.supabaseKey = resolveValue(props, "supabase.key", "SUPABASE_KEY", "SUPABASE_KEY", "");
        String bucket = resolveValue(
                props,
                "supabase.storage.bucket",
                "SUPABASE_STORAGE_BUCKET",
                "SUPABASE_STORAGE_BUCKET",
                DEFAULT_SUPABASE_STORAGE_BUCKET
        );
        this.supabaseStorageBucket = bucket.isEmpty() ? DEFAULT_SUPABASE_STORAGE_BUCKET : bucket;
    }

    /**
     * Konstruktor injeksi langsung (digunakan terutama pada pengujian JUnit 5 Greybox/Unit tanpa file fisik).
     */
    public ConfigLoader(String dbUrl, String dbUser, String dbPass, String geminiApiKey, String geminiModel) {
        this(dbUrl, dbUser, dbPass, geminiApiKey, geminiModel, "", "", DEFAULT_SUPABASE_STORAGE_BUCKET);
    }

    /**
     * Konstruktor injeksi lengkap termasuk konfigurasi Supabase Object Storage untuk skenario uji v2.1.
     */
    public ConfigLoader(
            String dbUrl,
            String dbUser,
            String dbPass,
            String geminiApiKey,
            String geminiModel,
            String supabaseUrl,
            String supabaseKey,
            String supabaseStorageBucket
    ) {
        this.configFile = DEFAULT_CONFIG_PATH;
        this.dbUrl = safeTrim(dbUrl);
        this.dbUser = safeTrim(dbUser);
        this.dbPass = dbPass == null ? "" : dbPass;
        this.geminiApiKey = safeTrim(geminiApiKey);
        String model = safeTrim(geminiModel);
        this.geminiModel = model.isEmpty() ? DEFAULT_GEMINI_MODEL : model;
        this.supabaseUrl = stripTrailingSlash(safeTrim(supabaseUrl));
        this.supabaseKey = safeTrim(supabaseKey);
        String bucket = safeTrim(supabaseStorageBucket);
        this.supabaseStorageBucket = bucket.isEmpty() ? DEFAULT_SUPABASE_STORAGE_BUCKET : bucket;
    }

    /**
     * Factory method standar lintas platform yang mencari {@code config.properties} secara berurutan pada:
     * <ol>
     *     <li>Direktori kerja saat ini ({@code ./config.properties}) — mode pengembangan / CLI.</li>
     *     <li>Direktori profil pengguna ({@code ~/.tcrm/config.properties}) — override per-user tanpa menyentuh folder instalasi sistem.</li>
     *     <li>Direktori bundel aplikasi tempat {@code teknotama-crm.jar} dipasang (mendukung installer native {@code jpackage}
     *         pada Windows {@code app\}, macOS {@code Contents/app/}, dan Linux {@code lib/app/}, serta klik-ganda JAR langsung).</li>
     *     <li>Jalur relatif terhadap launcher native {@code -Djpackage.app-path} lintas sistem operasi.</li>
     * </ol>
     * Dengan rantai resolusi ini, pengguna akhir yang menginstal paket native ({@code .exe/.msi}, {@code .dmg}, {@code .deb})
     * dapat langsung menjalankan aplikasi dari Desktop / Start Menu tanpa setup {@code .env} manual ({@code NFR.TCRM.01-002}).
     */
    public static ConfigLoader loadDefault() {
        return new ConfigLoader(resolveDefaultConfigPath());
    }

    /**
     * Menentukan path {@code config.properties} aktif berdasarkan lingkungan runtime JVM &amp; {@code jpackage}.
     */
    public static Path resolveDefaultConfigPath() {
        Path workingDirConfig = DEFAULT_CONFIG_PATH;
        String userHome = System.getProperty("user.home", "");
        Path codeSourceDir = detectCodeSourceDirectory();
        String jpackageAppPath = System.getProperty("jpackage.app-path", "");
        List<Path> candidates = buildCandidateConfigPaths(workingDirConfig, userHome, codeSourceDir, jpackageAppPath);
        return selectExistingConfigPath(candidates, DEFAULT_CONFIG_PATH);
    }

    /**
     * Menyusun daftar kandidat lokasi {@code config.properties} lintas OS (Windows, macOS, Linux) tanpa duplikasi urutan.
     */
    public static List<Path> buildCandidateConfigPaths(
            Path workingDirConfig,
            String userHome,
            Path codeSourceDir,
            String jpackageAppPath
    ) {
        Set<Path> ordered = new LinkedHashSet<>();
        if (workingDirConfig != null) {
            ordered.add(workingDirConfig);
        }
        if (userHome != null && !userHome.isBlank()) {
            ordered.add(Paths.get(userHome.trim(), USER_CONFIG_DIR_NAME, CONFIG_FILE_NAME));
        }
        if (codeSourceDir != null) {
            ordered.add(codeSourceDir.resolve(CONFIG_FILE_NAME));
        }
        if (jpackageAppPath != null && !jpackageAppPath.isBlank()) {
            try {
                Path launcher = Paths.get(jpackageAppPath.trim()).toAbsolutePath().normalize();
                Path launcherDir = launcher.getParent();
                if (launcherDir != null) {
                    // Windows jpackage: <InstallDir>\TeknotamaCRM.exe -> <InstallDir>\app\config.properties
                    ordered.add(launcherDir.resolve(CONFIG_FILE_NAME));
                    ordered.add(launcherDir.resolve("app").resolve(CONFIG_FILE_NAME));
                    Path parentDir = launcherDir.getParent();
                    if (parentDir != null) {
                        // macOS jpackage: TeknotamaCRM.app/Contents/MacOS/TeknotamaCRM -> Contents/app/config.properties
                        ordered.add(parentDir.resolve("app").resolve(CONFIG_FILE_NAME));
                        // Linux jpackage: /opt/teknotama-crm/bin/TeknotamaCRM -> /opt/teknotama-crm/lib/app/config.properties
                        ordered.add(parentDir.resolve("lib").resolve("app").resolve(CONFIG_FILE_NAME));
                    }
                }
            } catch (Exception ignored) {
                // Abaikan bila properti jpackage.app-path berisi karakter path tidak valid pada OS target
            }
        }
        return new ArrayList<>(ordered);
    }

    /**
     * Memilih berkas {@code config.properties} pertama yang benar-benar ada di disk dan sudah berisi
     * konfigurasi nyata (bukan sekadar template placeholder); jika belum ada yang valid, jatuh kembali ke
     * berkas pertama yang ada atau {@code fallbackPath}.
     */
    public static Path selectExistingConfigPath(List<Path> candidates, Path fallbackPath) {
        Path firstExisting = null;
        if (candidates != null) {
            for (Path candidate : candidates) {
                if (candidate != null && Files.isRegularFile(candidate)) {
                    if (firstExisting == null) {
                        firstExisting = candidate;
                    }
                    if (new ConfigLoader(candidate).hasDatabaseConfig()) {
                        return candidate;
                    }
                }
            }
        }
        return firstExisting != null ? firstExisting : fallbackPath;
    }

    private static Path detectCodeSourceDirectory() {
        try {
            CodeSource codeSource = ConfigLoader.class.getProtectionDomain().getCodeSource();
            if (codeSource == null) {
                return null;
            }
            URL location = codeSource.getLocation();
            if (location == null) {
                return null;
            }
            Path codePath = Paths.get(location.toURI()).toAbsolutePath().normalize();
            return Files.isDirectory(codePath) ? codePath : codePath.getParent();
        } catch (URISyntaxException | SecurityException | IllegalArgumentException ex) {
            return null;
        }
    }

    public Path getConfigFile() {
        return configFile;
    }

    public boolean hasConfigFile() {
        return configFile != null && Files.isRegularFile(configFile);
    }

    /**
     * Memvalidasi apakah kredensial basis data sudah diisi nyata (menolak string kosong maupun teks placeholder
     * seperti {@code YOUR_PROJECT_REF} dari {@code config.example.properties}).
     */
    public boolean hasDatabaseConfig() {
        if (dbUrl.isEmpty() || dbUrl.contains("YOUR_PROJECT_REF") || dbUrl.contains("YOUR_")) {
            return false;
        }
        // Izinkan mode H2 in-memory tanpa password non-kosong saat skenario pengujian.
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

    /**
     * Mengembalikan kunci Gemini API dalam pembungkus {@link Optional} (kosong jika belum diisi/masih placeholder),
     * mendukung prinsip <i>Graceful Degradation</i> ({@code NFR.TCRM.01-003}).
     */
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
     * Mengembalikan URL dasar proyek Supabase ({@code supabase.url}) dalam pembungkus {@link Optional}
     * tanpa trailing slash, atau kosong jika belum diisi / masih berupa placeholder.
     */
    public Optional<String> getSupabaseUrl() {
        if (supabaseUrl.isEmpty() || supabaseUrl.contains("YOUR_")) {
            return Optional.empty();
        }
        return Optional.of(supabaseUrl);
    }

    /**
     * Mengembalikan kunci akses Supabase Storage ({@code supabase.key}) dalam pembungkus {@link Optional},
     * atau kosong jika belum diisi / masih berupa placeholder.
     */
    public Optional<String> getSupabaseKey() {
        if (supabaseKey.isEmpty() || supabaseKey.contains("YOUR_")) {
            return Optional.empty();
        }
        return Optional.of(supabaseKey);
    }

    public String getSupabaseStorageBucket() {
        return supabaseStorageBucket.isEmpty() ? DEFAULT_SUPABASE_STORAGE_BUCKET : supabaseStorageBucket;
    }

    /** Mengembalikan {@code true} bila URL dan kunci Supabase Storage telah dikonfigurasi nyata. */
    public boolean hasSupabaseStorageConfig() {
        return getSupabaseUrl().isPresent() && getSupabaseKey().isPresent();
    }

    /**
     * Menghasilkan ringkasan target basis data yang aman ditampilkan pada status bar UI
     * dengan mengekstrak host &amp; port via {@link URI} tanpa pernah mengekspos kredensial.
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
                // Hapus awalan "jdbc:" agar bisa diparsing standar oleh java.net.URI.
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

    // try-with-resources otomatis menutup stream pembaca berkas walau terjadi IOException.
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

    // Prioritas resolusi: properti utama -> properti alternatif -> environment variable OS -> nilai default.
    private static String resolveValue(
            Properties props,
            String propKey,
            String fallbackPropKey,
            String envKey,
            String defaultVal
    ) {
        String val = props.getProperty(propKey);
        if ((val == null || val.isBlank()) && fallbackPropKey != null) {
            val = props.getProperty(fallbackPropKey);
        }
        if (val == null || val.isBlank()) {
            val = System.getenv(envKey);
        }
        if (val == null || val.isBlank()) {
            return defaultVal;
        }
        // Jangan men-trim DB_PASS karena sandi bisa saja secara sah memiliki spasi di tepi, meski jarang.
        return "DB_PASS".equals(propKey) ? val : val.trim();
    }

    private static String stripTrailingSlash(String url) {
        String result = url == null ? "" : url.trim();
        while (result.endsWith("/")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }

    private static String safeTrim(String val) {
        return val == null ? "" : val.trim();
    }
}
