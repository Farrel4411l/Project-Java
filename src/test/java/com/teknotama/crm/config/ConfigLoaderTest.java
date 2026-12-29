package com.teknotama.crm.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pengujian Whitebox resolusi konfigurasi lintas OS ({@code jpackage} Windows, macOS, Linux, dan override profil user)
 * pada {@link ConfigLoader} untuk mendukung distribusi installer siap pakai tanpa setup {@code .env} manual
 * ({@code SRS.TCRM.01-001}, {@code NFR.TCRM.01-001}, {@code NFR.TCRM.01-002}).
 */
class ConfigLoaderTest {

    private static final String VALID_PROPS = """
            DB_URL=jdbc:postgresql://aws-0-ap-southeast-1.pooler.supabase.com:6543/postgres?sslmode=require
            DB_USER=tcrm_app_client.projectref
            DB_PASS=secretProdPass123
            supabase.url=https://projectref.supabase.co
            supabase.key=anonOrScopedKey123
            supabase.storage.bucket=lead-docs
            """;

    private static final String PLACEHOLDER_PROPS = """
            DB_URL=jdbc:postgresql://aws-0-ap-southeast-1.pooler.supabase.com:6543/postgres?sslmode=require
            DB_USER=postgres.YOUR_PROJECT_REF
            DB_PASS=YOUR_SUPABASE_DB_PASSWORD
            """;

    @Test
    void bundledAppDirectoryConfigShouldResolveAcrossWindowsMacAndLinuxJpackageLayouts(@TempDir Path tempDir) throws IOException {
        Path missingWorkDirConfig = tempDir.resolve("cwd").resolve("config.properties");
        Path emptyHome = tempDir.resolve("home");

        // 1. Simulasi tata letak Windows jpackage: <InstallDir>\TeknotamaCRM.exe & <InstallDir>\app\config.properties
        Path winRoot = tempDir.resolve("win-install");
        Path winAppDir = Files.createDirectories(winRoot.resolve("app"));
        Path winExe = winRoot.resolve("TeknotamaCRM.exe");
        Path winBundledConfig = winAppDir.resolve("config.properties");
        Files.writeString(winBundledConfig, VALID_PROPS, StandardCharsets.UTF_8);

        List<Path> winCandidates = ConfigLoader.buildCandidateConfigPaths(
                missingWorkDirConfig, emptyHome.toString(), null, winExe.toString()
        );
        Path resolvedWin = ConfigLoader.selectExistingConfigPath(winCandidates, ConfigLoader.DEFAULT_CONFIG_PATH);
        assertEquals(winBundledConfig.toAbsolutePath().normalize(), resolvedWin.toAbsolutePath().normalize());
        assertTrue(new ConfigLoader(resolvedWin).hasDatabaseConfig());

        // 2. Simulasi tata letak macOS jpackage: TeknotamaCRM.app/Contents/MacOS/TeknotamaCRM -> Contents/app/config.properties
        Path macContents = tempDir.resolve("TeknotamaCRM.app").resolve("Contents");
        Path macLauncher = Files.createDirectories(macContents.resolve("MacOS")).resolve("TeknotamaCRM");
        Path macBundledConfig = Files.createDirectories(macContents.resolve("app")).resolve("config.properties");
        Files.writeString(macBundledConfig, VALID_PROPS, StandardCharsets.UTF_8);

        List<Path> macCandidates = ConfigLoader.buildCandidateConfigPaths(
                missingWorkDirConfig, emptyHome.toString(), null, macLauncher.toString()
        );
        Path resolvedMac = ConfigLoader.selectExistingConfigPath(macCandidates, ConfigLoader.DEFAULT_CONFIG_PATH);
        assertEquals(macBundledConfig.toAbsolutePath().normalize(), resolvedMac.toAbsolutePath().normalize());

        // 3. Simulasi tata letak Linux jpackage (.deb): /opt/teknotama-crm/bin/TeknotamaCRM -> /opt/teknotama-crm/lib/app/config.properties
        Path linuxRoot = tempDir.resolve("opt").resolve("teknotama-crm");
        Path linuxLauncher = Files.createDirectories(linuxRoot.resolve("bin")).resolve("TeknotamaCRM");
        Path linuxBundledConfig = Files.createDirectories(linuxRoot.resolve("lib").resolve("app")).resolve("config.properties");
        Files.writeString(linuxBundledConfig, VALID_PROPS, StandardCharsets.UTF_8);

        List<Path> linuxCandidates = ConfigLoader.buildCandidateConfigPaths(
                missingWorkDirConfig, emptyHome.toString(), null, linuxLauncher.toString()
        );
        Path resolvedLinux = ConfigLoader.selectExistingConfigPath(linuxCandidates, ConfigLoader.DEFAULT_CONFIG_PATH);
        assertEquals(linuxBundledConfig.toAbsolutePath().normalize(), resolvedLinux.toAbsolutePath().normalize());
    }

    @Test
    void userProfileOverrideShouldTakePrecedenceAndPlaceholderShouldSkipToValidBundledConfig(@TempDir Path tempDir) throws IOException {
        // Jika di direktori kerja hanya ada placeholder, sistem harus otomatis lanjut mengambil config bundel yang valid
        Path cwdPlaceholder = Files.createDirectories(tempDir.resolve("cwd")).resolve("config.properties");
        Files.writeString(cwdPlaceholder, PLACEHOLDER_PROPS, StandardCharsets.UTF_8);

        Path bundledDir = Files.createDirectories(tempDir.resolve("bundled-app"));
        Path bundledConfig = bundledDir.resolve("config.properties");
        Files.writeString(bundledConfig, VALID_PROPS, StandardCharsets.UTF_8);

        Path homeDir = Files.createDirectories(tempDir.resolve("user-home"));
        List<Path> candidatesNoHome = ConfigLoader.buildCandidateConfigPaths(
                cwdPlaceholder, homeDir.toString(), bundledDir, ""
        );
        assertEquals(bundledConfig, ConfigLoader.selectExistingConfigPath(candidatesNoHome, ConfigLoader.DEFAULT_CONFIG_PATH));

        // Jika pengguna menaruh override valid di ~/.tcrm/config.properties, override user harus menang atas bundel
        Path userOverride = Files.createDirectories(homeDir.resolve(".tcrm")).resolve("config.properties");
        Files.writeString(userOverride, VALID_PROPS.replace("lead-docs", "custom-bucket"), StandardCharsets.UTF_8);

        List<Path> candidatesWithHome = ConfigLoader.buildCandidateConfigPaths(
                cwdPlaceholder, homeDir.toString(), bundledDir, ""
        );
        Path selected = ConfigLoader.selectExistingConfigPath(candidatesWithHome, ConfigLoader.DEFAULT_CONFIG_PATH);
        assertEquals(userOverride, selected);
        assertEquals("custom-bucket", new ConfigLoader(selected).getSupabaseStorageBucket());
    }

    @Test
    void missingAllCandidatesShouldFallbackCleanlyToDefaultPath(@TempDir Path tempDir) {
        Path nonExistentCwd = tempDir.resolve("empty-cwd").resolve("config.properties");
        List<Path> candidates = ConfigLoader.buildCandidateConfigPaths(
                nonExistentCwd, tempDir.resolve("empty-home").toString(), tempDir.resolve("empty-app"), ""
        );
        Path fallback = ConfigLoader.DEFAULT_CONFIG_PATH;
        assertEquals(fallback, ConfigLoader.selectExistingConfigPath(candidates, fallback));
    }
}
