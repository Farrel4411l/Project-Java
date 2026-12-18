package com.teknotama.crm.dao;

import com.teknotama.crm.config.ConfigLoader;
import com.teknotama.crm.config.DatabaseManager;
import com.teknotama.crm.model.DocBillingStatus;
import com.teknotama.crm.model.FollowupLog;
import com.teknotama.crm.model.Lead;
import com.teknotama.crm.model.LeadAttachment;
import com.teknotama.crm.model.LeadStatus;
import com.teknotama.crm.model.ServiceCategory;
import com.teknotama.crm.model.User;
import com.teknotama.crm.service.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Greybox integration test untuk {@link DatabaseManager}, {@link ConfigLoader}, {@link PostgresUserDao},
 * {@link PostgresLeadDao}, {@link PostgresFollowupLogDao}, dan {@link PostgresAttachmentDao}
 * menggunakan basis data H2 in-memory dalam PostgreSQL compatibility mode terhadap skema riil 4-tabel 3NF
 * {@code data/schema_postgres.sql}.
 */
class PostgresDaoIntegrationTest {

    @TempDir
    Path tempDir;

    private DatabaseManager databaseManager;
    private PostgresUserDao userDao;
    private PostgresLeadDao leadDao;
    private PostgresFollowupLogDao logDao;
    private PostgresAttachmentDao attachmentDao;
    private User userA;
    private User userB;

    @BeforeEach
    void setUp() throws SQLException {
        String dbName = "tcrm_test_" + UUID.randomUUID().toString().replace("-", "");
        String h2Url = "jdbc:h2:mem:" + dbName + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1";
        databaseManager = new DatabaseManager(h2Url, "sa", "", Paths.get("data", "schema_postgres.sql"));
        databaseManager.initializeSchema();

        userDao = new PostgresUserDao(databaseManager);
        leadDao = new PostgresLeadDao(databaseManager);
        logDao = new PostgresFollowupLogDao(databaseManager);
        attachmentDao = new PostgresAttachmentDao(databaseManager);

        userDao.seedDefaultUsersIfEmpty();
        userA = userDao.findByUsername("bram").orElseThrow();
        userB = userDao.findByUsername("marketing_b").orElseThrow();
    }

    private Lead buildLead(String company, String pic, String location, LeadStatus status, String followupDate, Long assignedTo, Long updatedBy) {
        Lead lead = new Lead();
        lead.setCompanyName(company);
        lead.setPicName(pic);
        lead.setEmail(pic.toLowerCase().replace(" ", "") + "@klien.co.id");
        lead.setWhatsapp("081234567890");
        lead.setLocation(location);
        lead.setServiceCategory(ServiceCategory.FIREWALL_VPN);
        lead.setStatus(status);
        lead.setFollowupDate(followupDate);
        lead.setBoqSummary("1x Firewall HA");
        lead.setBlockerReason("Menunggu Keputusan / Budget Klien");
        lead.setDocStatus(DocBillingStatus.BELUM_ADA);
        lead.setSalesNotes("[2026-12-18 | Pak Bram Bravo] Diskusi awal");
        lead.setAssignedTo(assignedTo);
        lead.setUpdatedBy(updatedBy);
        return lead;
    }

    @Test
    void initializeSchemaShouldBeIdempotentAndSeedUsersSafely() throws SQLException {
        databaseManager.initializeSchema();
        userDao.seedDefaultUsersIfEmpty();

        assertTrue(databaseManager.testConnection());
        List<User> users = userDao.findAllUsers();
        assertEquals(2, users.size());
        assertTrue(PasswordHasher.verify("teknotama123", userA.getPasswordHash()));
        assertTrue(PasswordHasher.verify("teknotama123", userB.getPasswordHash()));
        assertEquals("Pak Bram Bravo", userA.getDisplayName());
        assertEquals("Tim Marketing B", userB.getDisplayName());
    }

    @Test
    void insertAndFindAllShouldOrderPrioritiesAndJoinMultiUserNames() throws SQLException {
        Lead wonLama = leadDao.insert(buildLead("PT Won Lama", "Adi", "Jakarta", LeadStatus.WON, "2026-11-10", userA.getId(), userA.getId()));
        Lead lostBaru = leadDao.insert(buildLead("PT Lost Baru", "Zaki", "Bogor", LeadStatus.LOST, "2026-11-05", userB.getId(), userB.getId()));
        leadDao.insert(buildLead("PT Tanpa Tanggal", "Bima", "Bandung", LeadStatus.NEW_LEAD, "", userA.getId(), userA.getId()));
        leadDao.insert(buildLead("PT Jauh", "Citra", "Surabaya", LeadStatus.QUOTATION, "2026-12-25", userB.getId(), userA.getId()));
        leadDao.insert(buildLead("PT Terdekat", "Dian", "Bekasi", LeadStatus.SITE_SURVEY, "2026-12-01", userA.getId(), userB.getId()));

        try (Connection conn = databaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("UPDATE leads SET updated_at = TIMESTAMP '2026-11-01 09:00:00' WHERE id = " + wonLama.getId());
            stmt.executeUpdate("UPDATE leads SET updated_at = TIMESTAMP '2026-12-05 15:00:00' WHERE id = " + lostBaru.getId());
        }

        List<Lead> leads = leadDao.findAll();
        assertEquals(5, leads.size());
        assertEquals("PT Terdekat", leads.get(0).getCompanyName());
        assertEquals("Pak Bram Bravo", leads.get(0).getAssignedToName());
        assertEquals("Tim Marketing B", leads.get(0).getUpdatedByName());
        assertEquals("PT Jauh", leads.get(1).getCompanyName());
        assertEquals("PT Tanpa Tanggal", leads.get(2).getCompanyName());
        assertEquals("PT Lost Baru", leads.get(3).getCompanyName());
        assertEquals("PT Won Lama", leads.get(4).getCompanyName());
    }

    @Test
    void updateAndFollowupLogsShouldSupportMultiUserAttributionAndCascadeDelete() throws SQLException {
        Lead lead = leadDao.insert(buildLead("PT Awal", "Eka", "Depok", LeadStatus.NEW_LEAD, "2026-12-20", userA.getId(), userA.getId()));
        assertTrue(lead.getId() > 0);

        // Pengguna A & Pengguna B menambahkan log komunikasi ke followup_logs
        logDao.insertLog(new FollowupLog(lead.getId(), userA.getId(), userA.getDisplayName(), LocalDate.of(2026, 12, 16), "Kunjungan awal ke site"));
        logDao.insertLog(new FollowupLog(lead.getId(), userB.getId(), userB.getDisplayName(), LocalDate.of(2026, 12, 18), "Kirim revisi BOQ ke PIC"));

        List<FollowupLog> logs = logDao.findByLeadId(lead.getId());
        assertEquals(2, logs.size());
        assertEquals("Tim Marketing B", logs.get(0).getAuthorName());
        assertTrue(logs.get(0).formatTimelineEntry().contains("[2026-12-18 | Tim Marketing B]"));
        assertEquals("Pak Bram Bravo", logs.get(1).getAuthorName());

        // Pengguna B memperbarui status menjadi Won
        lead.setCompanyName("PT Awal Revisi");
        lead.setStatus(LeadStatus.WON);
        lead.setFollowupDate("");
        lead.setUpdatedBy(userB.getId());
        lead.setDocStatus(DocBillingStatus.SIAP_TAGIH);
        assertTrue(leadDao.update(lead));

        Lead reloaded = leadDao.findAll().get(0);
        assertEquals("PT Awal Revisi", reloaded.getCompanyName());
        assertEquals(LeadStatus.WON, reloaded.getStatus());
        assertEquals("Tim Marketing B", reloaded.getUpdatedByName());
        assertEquals(DocBillingStatus.SIAP_TAGIH, reloaded.getDocStatus());

        // Hapus lead harus cascade menghapus followup_logs
        assertTrue(leadDao.delete(lead.getId()));
        assertTrue(logDao.findByLeadId(lead.getId()).isEmpty());
        assertFalse(leadDao.delete(99999L));
    }

    @Test
    void searchAndFilterShouldUseIlikeAndResistSqlInjection() throws SQLException {
        leadDao.insert(buildLead("PT Alpha Logistik", "Budi", "Jakarta Utara", LeadStatus.SITE_SURVEY, "2026-12-22", userA.getId(), userA.getId()));
        leadDao.insert(buildLead("CV Beta Medika", "Sari", "Cikarang", LeadStatus.QUOTATION, "2026-12-24", userB.getId(), userB.getId()));
        leadDao.insert(buildLead("PT Gamma Energi", "Budi Hartono", "Bekasi", LeadStatus.WON, "2026-11-20", userA.getId(), userA.getId()));

        assertEquals(1, leadDao.searchAndFilter("CIKARANG", null).size());
        assertEquals(2, leadDao.searchAndFilter("budi", null).size());
        assertEquals(1, leadDao.searchAndFilter("budi", LeadStatus.SITE_SURVEY).size());
        assertEquals(1, leadDao.searchAndFilter(null, LeadStatus.WON).size());

        List<Lead> injectionResult = leadDao.searchAndFilter("'; DROP TABLE leads; --", null);
        assertTrue(injectionResult.isEmpty());
        assertEquals(3, leadDao.findAll().size(), "Tabel leads harus tetap utuh setelah percobaan SQL injection");
    }

    @Test
    void leadAttachmentsShouldInsertJoinUsersEnforce5MbCheckAndCascadeOnLeadDelete() throws SQLException {
        Lead lead = leadDao.insert(buildLead("PT Bukti Site", "Rina", "Ciawi", LeadStatus.WON, "", userA.getId(), userA.getId()));

        LeadAttachment att1 = attachmentDao.insert(new LeadAttachment(
                lead.getId(),
                userA.getId(),
                "foto_survey_1.jpg",
                "image/jpeg",
                2048L,
                "lead-docs",
                "leads/" + lead.getId() + "/uuid1_foto_survey_1.jpg",
                "Tiang hotspot gedung A"
        ));
        LeadAttachment att2 = attachmentDao.insert(new LeadAttachment(
                lead.getId(),
                userB.getId(),
                "rack_noc_2.png",
                "image/png",
                3L * 1024L * 1024L,
                "lead-docs",
                "leads/" + lead.getId() + "/uuid2_rack_noc_2.png",
                "Instalasi switch core"
        ));

        assertTrue(att1.getId() > 0);
        assertTrue(att2.getId() > att1.getId());

        List<LeadAttachment> list = attachmentDao.findByLeadId(lead.getId());
        assertEquals(2, list.size());
        assertEquals("rack_noc_2.png", list.get(0).getFileName());
        assertEquals("Tim Marketing B", list.get(0).getUploadedByName());
        assertEquals("3.00 MB", list.get(0).getFormattedSize());
        assertEquals("Pak Bram Bravo", list.get(1).getUploadedByName());
        assertEquals("2.0 KB", list.get(1).getFormattedSize());

        // Constraint CHECK (file_size_bytes > 0 AND file_size_bytes <= 5242880) di DB
        LeadAttachment zeroSize = new LeadAttachment(
                lead.getId(), userA.getId(), "nol.jpg", "image/jpeg", 0L,
                "lead-docs", "leads/" + lead.getId() + "/nol.jpg", ""
        );
        assertThrows(SQLException.class, () -> attachmentDao.insert(zeroSize));

        LeadAttachment over5Mb = new LeadAttachment(
                lead.getId(), userA.getId(), "jumbo.jpg", "image/jpeg", 5_242_881L,
                "lead-docs", "leads/" + lead.getId() + "/jumbo.jpg", ""
        );
        assertThrows(SQLException.class, () -> attachmentDao.insert(over5Mb));

        // Hapus satu lampiran langsung
        assertTrue(attachmentDao.delete(att1.getId()));
        assertFalse(attachmentDao.delete(99999L));
        assertEquals(1, attachmentDao.findByLeadId(lead.getId()).size());

        // Hapus lead induk wajib men-cascade penghapusan sisa baris metadata di lead_attachments
        assertTrue(leadDao.delete(lead.getId()));
        assertTrue(attachmentDao.findByLeadId(lead.getId()).isEmpty());
    }

    @Test
    void configLoaderShouldLoadPropertiesRejectPlaceholdersAndMaskHost() throws IOException {
        Path placeholderFile = tempDir.resolve("example.properties");
        Files.writeString(placeholderFile, """
                DB_URL=jdbc:postgresql://aws-0-ap-southeast-1.pooler.supabase.com:6543/postgres?sslmode=require
                DB_USER=postgres.YOUR_PROJECT_REF
                DB_PASS=YOUR_SUPABASE_DB_PASSWORD
                GEMINI_API_KEY=YOUR_GEMINI_API_KEY
                supabase.url=https://YOUR_PROJECT_REF.supabase.co
                supabase.key=YOUR_SUPABASE_SERVICE_OR_ANON_KEY
                supabase.storage.bucket=lead-docs
                """, StandardCharsets.UTF_8);
        ConfigLoader exampleCfg = new ConfigLoader(placeholderFile);
        assertFalse(exampleCfg.hasDatabaseConfig());
        assertEquals(Optional.empty(), exampleCfg.getGeminiApiKey());
        assertFalse(exampleCfg.hasSupabaseStorageConfig());
        assertEquals(Optional.empty(), exampleCfg.getSupabaseUrl());
        assertEquals(Optional.empty(), exampleCfg.getSupabaseKey());
        assertEquals("lead-docs", exampleCfg.getSupabaseStorageBucket());

        Path validFile = tempDir.resolve("real.properties");
        Files.writeString(validFile, """
                DB_URL=jdbc:postgresql://db.example.supabase.co:5432/postgres?sslmode=require
                DB_USER=postgres.demo
                DB_PASS=SuperSecretPass!
                GEMINI_API_KEY=demo-key-123
                GEMINI_MODEL=gemini-3.5-flash-lite
                supabase.url=https://demo.supabase.co/
                supabase.key=anon-demo-key
                supabase.storage.bucket=custom-bucket
                """, StandardCharsets.UTF_8);
        ConfigLoader validCfg = new ConfigLoader(validFile);
        assertTrue(validCfg.hasDatabaseConfig());
        assertEquals("demo-key-123", validCfg.getGeminiApiKey().orElseThrow());
        assertEquals("gemini-3.5-flash-lite", validCfg.getGeminiModel());
        assertEquals("gemini-3.5-flash-lite", exampleCfg.getGeminiModel());
        assertTrue(validCfg.hasSupabaseStorageConfig());
        assertEquals("https://demo.supabase.co", validCfg.getSupabaseUrl().orElseThrow());
        assertEquals("anon-demo-key", validCfg.getSupabaseKey().orElseThrow());
        assertEquals("custom-bucket", validCfg.getSupabaseStorageBucket());
        String masked = validCfg.getMaskedDbSummary();
        assertNotNull(masked);
        assertTrue(masked.contains("db.example.supabase.co"));
        assertFalse(masked.contains("SuperSecretPass"));
    }

    @Test
    void saveWithLogsShouldCommitAtomicallyAndRollbackLeadOnLogFailure() throws SQLException {
        // Skenario 1: Insert baru + 2 log valid -> semua tersimpan atomik
        Lead atomicLead = buildLead("PT Atomik Sukses", "Hana", "Jakarta Selatan", LeadStatus.CONTACTED, "2026-12-23", userA.getId(), userA.getId());
        List<FollowupLog> validLogs = List.of(
                new FollowupLog(0L, userA.getId(), userA.getDisplayName(), LocalDate.of(2026, 12, 18), "Kirim profil perusahaan"),
                new FollowupLog(0L, userB.getId(), userB.getDisplayName(), LocalDate.of(2026, 12, 19), "Konfirmasi jadwal survey")
        );
        Lead saved = leadDao.saveWithLogs(atomicLead, validLogs);
        assertTrue(saved.getId() > 0);
        assertEquals(1, leadDao.findAll().size());
        assertEquals(2, logDao.findByLeadId(saved.getId()).size());

        // Skenario 2: Log ke-2 melanggar FK author_id (999999) -> seluruh transaksi ROLLBACK (tidak ada lead duplikat)
        Lead failingLead = buildLead("PT Harus Rollback", "Dodi", "Bandung", LeadStatus.NEW_LEAD, "2026-12-28", userA.getId(), userA.getId());
        List<FollowupLog> brokenLogs = List.of(
                new FollowupLog(0L, userA.getId(), userA.getDisplayName(), LocalDate.of(2026, 12, 18), "Log pertama valid"),
                new FollowupLog(0L, 999999L, "Hantu", LocalDate.of(2026, 12, 19), "Log gagal FK")
        );
        assertThrows(SQLException.class, () -> leadDao.saveWithLogs(failingLead, brokenLogs));
        assertEquals(0L, failingLead.getId(), "ID lead gagal harus kembali ke 0 pasca-rollback");
        assertEquals(1, leadDao.findAll().size(), "Rollback harus mencegah terciptanya baris lead parsial/duplikat");
    }

    @Test
    void databaseManagerShouldAutoInjectPrepareThresholdZeroForPostgresUrls() {
        String poolerUrlWithoutParam = "jdbc:postgresql://aws-1-eu-west-1.pooler.supabase.com:6543/postgres?sslmode=require";
        DatabaseManager pgDb = new DatabaseManager(poolerUrlWithoutParam, "postgres.demo", "secret", Paths.get("data", "schema_postgres.sql"));
        Properties props = pgDb.buildConnectionProperties(poolerUrlWithoutParam);
        assertEquals("0", props.getProperty("prepareThreshold"));
        assertEquals("10", props.getProperty("connectTimeout"));
        assertEquals("15", props.getProperty("socketTimeout"));

        String explicitUrl = poolerUrlWithoutParam + "&prepareThreshold=5&connectTimeout=20";
        Properties explicitProps = pgDb.buildConnectionProperties(explicitUrl);
        assertFalse(explicitProps.containsKey("prepareThreshold"));
        assertFalse(explicitProps.containsKey("connectTimeout"));
        assertEquals("15", explicitProps.getProperty("socketTimeout"));
    }
}
