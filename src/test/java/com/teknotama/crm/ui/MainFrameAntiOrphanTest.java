package com.teknotama.crm.ui;

import com.sun.net.httpserver.HttpServer;
import com.teknotama.crm.config.DatabaseManager;
import com.teknotama.crm.dao.PostgresAttachmentDao;
import com.teknotama.crm.dao.PostgresLeadDao;
import com.teknotama.crm.dao.PostgresUserDao;
import com.teknotama.crm.model.DocBillingStatus;
import com.teknotama.crm.model.Lead;
import com.teknotama.crm.model.LeadAttachment;
import com.teknotama.crm.model.LeadStatus;
import com.teknotama.crm.model.ServiceCategory;
import com.teknotama.crm.model.User;
import com.teknotama.crm.service.SupabaseStorageService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration &amp; regression test untuk perilaku fail-closed anti-orphan pada
 * {@link MainFrame#deleteLeadWithCleanup(long, com.teknotama.crm.dao.LeadDao, com.teknotama.crm.dao.AttachmentDao, SupabaseStorageService)}
 * ({@code F-01}, {@code SRS.TCRM.01-010}, SDD Sec. 6.1.2).
 */
class MainFrameAntiOrphanTest {

    private PostgresLeadDao leadDao;
    private PostgresAttachmentDao attachmentDao;
    private User userA;
    private HttpServer server;

    @BeforeEach
    void setUp() throws SQLException {
        String dbName = "tcrm_orphan_" + UUID.randomUUID().toString().replace("-", "");
        String h2Url = "jdbc:h2:mem:" + dbName + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1";
        DatabaseManager databaseManager = new DatabaseManager(h2Url, "sa", "", Paths.get("data", "schema_postgres.sql"));
        databaseManager.initializeSchema();

        PostgresUserDao userDao = new PostgresUserDao(databaseManager);
        leadDao = new PostgresLeadDao(databaseManager);
        attachmentDao = new PostgresAttachmentDao(databaseManager);
        userDao.seedDefaultUsersIfEmpty();
        userA = userDao.findByUsername("bram").orElseThrow();
    }

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    private Lead insertSampleLeadWithAttachment(String companyName) throws SQLException {
        Lead lead = new Lead();
        lead.setCompanyName(companyName);
        lead.setPicName("Andi");
        lead.setEmail("andi@contoh.co.id");
        lead.setServiceCategory(ServiceCategory.ENTERPRISE_WIFI);
        lead.setStatus(LeadStatus.SITE_SURVEY);
        lead.setFollowupDate("2026-12-22");
        lead.setDocStatus(DocBillingStatus.MENUNGGU_DOK);
        lead.setAssignedTo(userA.getId());
        lead.setUpdatedBy(userA.getId());
        leadDao.insert(lead);

        attachmentDao.insert(new LeadAttachment(
                lead.getId(),
                userA.getId(),
                "foto_survey.jpg",
                "image/jpeg",
                1024L,
                "lead-docs",
                "leads/" + lead.getId() + "/uuid_foto_survey.jpg",
                "AP Lantai 1"
        ));
        return lead;
    }

    @Test
    void deleteLeadWithCleanupShouldAbortWhenLeadHasAttachmentsAndStorageUnconfiguredOrFails() throws Exception {
        Lead lead = insertSampleLeadWithAttachment("PT Anti Orphan Test");

        // Kasus 1: Storage belum dikonfigurasi -> gagal-batal, data lead & lampiran utuh
        SupabaseStorageService unconfigured = new SupabaseStorageService("", "", "lead-docs", Duration.ofSeconds(2));
        MainFrame.DeleteLeadOutcome unconfOutcome = MainFrame.deleteLeadWithCleanup(
                lead.getId(), leadDao, attachmentDao, unconfigured
        );
        assertFalse(unconfOutcome.success());
        assertTrue(unconfOutcome.message().contains("orphan"));
        assertEquals(1, leadDao.findAll().size());
        assertEquals(1, attachmentDao.findByLeadId(lead.getId()).size());

        // Kasus 2: Storage HTTP 500 saat DELETE -> gagal-batal, tidak memicu CASCADE hapus metadata
        AtomicInteger responseCode = new AtomicInteger(500);
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/storage/v1/object/lead-docs/", exchange -> {
            int code = responseCode.get();
            byte[] body = (code == 200 ? "{\"message\":\"Deleted\"}" : "{\"error\":\"storage down\"}").getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(code, body.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(body);
            }
        });
        server.start();

        String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
        SupabaseStorageService mockStorage = new SupabaseStorageService(baseUrl, "fake-key", "lead-docs", Duration.ofSeconds(5));

        MainFrame.DeleteLeadOutcome failOutcome = MainFrame.deleteLeadWithCleanup(
                lead.getId(), leadDao, attachmentDao, mockStorage
        );
        assertFalse(failOutcome.success());
        assertEquals(1, leadDao.findAll().size());
        assertEquals(1, attachmentDao.findByLeadId(lead.getId()).size());

        // Kasus 3: Storage HTTP 200 -> hapus bucket berhasil, baru hapus DB & CASCADE
        responseCode.set(200);
        MainFrame.DeleteLeadOutcome okOutcome = MainFrame.deleteLeadWithCleanup(
                lead.getId(), leadDao, attachmentDao, mockStorage
        );
        assertTrue(okOutcome.success());
        assertTrue(leadDao.findAll().isEmpty());
        assertTrue(attachmentDao.findByLeadId(lead.getId()).isEmpty());
    }

    @Test
    void deleteLeadWithCleanupShouldDeleteLeadDirectlyWhenNoAttachmentsExistEvenIfStorageUnconfigured() throws SQLException {
        Lead lead = new Lead();
        lead.setCompanyName("PT Tanpa Foto");
        lead.setEmail("no@foto.co.id");
        lead.setServiceCategory(ServiceCategory.FIBER_LAN);
        lead.setStatus(LeadStatus.NEW_LEAD);
        lead.setFollowupDate("2026-12-25");
        leadDao.insert(lead);

        SupabaseStorageService unconfigured = new SupabaseStorageService("", "", "lead-docs", Duration.ofSeconds(2));
        MainFrame.DeleteLeadOutcome outcome = MainFrame.deleteLeadWithCleanup(
                lead.getId(), leadDao, attachmentDao, unconfigured
        );
        assertTrue(outcome.success());
        assertTrue(leadDao.findAll().isEmpty());
    }
}
