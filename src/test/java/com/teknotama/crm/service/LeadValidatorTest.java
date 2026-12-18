package com.teknotama.crm.service;

import com.teknotama.crm.model.Lead;
import com.teknotama.crm.model.LeadStatus;
import com.teknotama.crm.model.ServiceCategory;
import com.teknotama.crm.ui.StatusCellRenderer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Whitebox unit test untuk {@link LeadValidator} (BR-01 s.d. BR-04) dan deteksi jatuh tempo {@link StatusCellRenderer} (BR-03).
 */
class LeadValidatorTest {

    private LeadValidator validator;

    @BeforeEach
    void setUp() {
        validator = new LeadValidator();
    }

    private Lead createValidActiveLead() {
        Lead lead = new Lead();
        lead.setCompanyName("PT Nusantara Infrastruktur");
        lead.setPicName("Budi Santoso");
        lead.setEmail("budi@nusantara.co.id");
        lead.setWhatsapp("081234567890");
        lead.setLocation("Jakarta Selatan");
        lead.setServiceCategory(ServiceCategory.FIBER_LAN);
        lead.setStatus(LeadStatus.SITE_SURVEY);
        lead.setFollowupDate("2026-12-05");
        return lead;
    }

    @Test
    void validLeadWithEmailAndWhatsappShouldPass() {
        List<String> errors = validator.validate(createValidActiveLead());
        assertTrue(errors.isEmpty(), "Seharusnya tidak ada error validasi: " + errors);
    }

    @Test
    void nullLeadShouldFail() {
        List<String> errors = validator.validate(null);
        assertFalse(errors.isEmpty());
    }

    @Test
    void blankCompanyNameShouldFail() {
        Lead lead = createValidActiveLead();
        lead.setCompanyName("   ");
        List<String> errors = validator.validate(lead);
        assertTrue(errors.stream().anyMatch(e -> e.contains("Nama Perusahaan")));
    }

    @Test
    void missingBothContactsShouldFail() {
        Lead lead = createValidActiveLead();
        lead.setEmail("");
        lead.setWhatsapp("  ");
        List<String> errors = validator.validate(lead);
        assertTrue(errors.stream().anyMatch(e -> e.contains("Minimal satu kontak")));
    }

    @Test
    void validEmailOnlyWithoutWhatsappShouldPass() {
        Lead lead = createValidActiveLead();
        lead.setWhatsapp("");
        List<String> errors = validator.validate(lead);
        assertTrue(errors.isEmpty(), "Email valid saja seharusnya diterima: " + errors);
    }

    @Test
    void validWhatsappPrefixesWithoutEmailShouldPass() {
        for (String wa : new String[]{"081234567890", "6281234567890", "+6281234567890", "+65912345678"}) {
            Lead lead = createValidActiveLead();
            lead.setEmail(null);
            lead.setWhatsapp(wa);
            List<String> errors = validator.validate(lead);
            assertTrue(errors.isEmpty(), "Format WA " + wa + " seharusnya valid, error: " + errors);
        }
    }

    @Test
    void invalidEmailShouldFail() {
        Lead lead = createValidActiveLead();
        lead.setEmail("budi-tanpa-at.co.id");
        List<String> errors = validator.validate(lead);
        assertTrue(errors.stream().anyMatch(e -> e.contains("Format Email")));
    }

    @Test
    void invalidWhatsappFormatsShouldFail() {
        for (String badWa : new String[]{"0812abc678", "081234", "081234567890123456", "12345678901", "0812-3456-7890"}) {
            Lead lead = createValidActiveLead();
            lead.setWhatsapp(badWa);
            List<String> errors = validator.validate(lead);
            assertTrue(errors.stream().anyMatch(e -> e.contains("No. WhatsApp")),
                    "Format WA buruk " + badWa + " harus ditolak");
        }
    }

    @Test
    void missingCategoryOrStatusShouldFail() {
        Lead lead = createValidActiveLead();
        lead.setServiceCategory(null);
        lead.setStatus(null);
        List<String> errors = validator.validate(lead);
        assertTrue(errors.stream().anyMatch(e -> e.contains("Kategori Layanan")));
        assertTrue(errors.stream().anyMatch(e -> e.contains("Status Pipeline")));
    }

    @Test
    void missingFollowupDateOnActiveStatusShouldFail() {
        Lead lead = createValidActiveLead();
        lead.setStatus(LeadStatus.QUOTATION);
        lead.setFollowupDate("");
        List<String> errors = validator.validate(lead);
        assertTrue(errors.stream().anyMatch(e -> e.contains("Tanggal Follow-Up wajib")));
    }

    @Test
    void missingFollowupDateOnWonOrLostShouldPass() {
        for (LeadStatus closed : new LeadStatus[]{LeadStatus.WON, LeadStatus.LOST}) {
            Lead lead = createValidActiveLead();
            lead.setStatus(closed);
            lead.setFollowupDate("");
            List<String> errors = validator.validate(lead);
            assertTrue(errors.isEmpty(), "Status " + closed + " boleh tanpa tanggal follow-up: " + errors);
        }
    }

    @Test
    void invalidCalendarOrWrongFormatDateShouldFail() {
        for (String badDate : new String[]{"05-12-2026", "2026/12/05", "2026-02-30", "2026-13-01", "bukan-tanggal"}) {
            Lead lead = createValidActiveLead();
            lead.setFollowupDate(badDate);
            List<String> errors = validator.validate(lead);
            assertTrue(errors.stream().anyMatch(e -> e.contains("YYYY-MM-DD")),
                    "Tanggal tidak valid '" + badDate + "' harus ditolak");
        }
    }

    @Test
    void followupOverdueDetectionShouldRespectClosedStatuses() {
        LocalDate ref = LocalDate.of(2026, 12, 1);

        Lead dueToday = createValidActiveLead();
        dueToday.setFollowupDate("2026-12-01");
        assertTrue(StatusCellRenderer.isFollowupDueOrOverdue(dueToday, ref));

        Lead overdue = createValidActiveLead();
        overdue.setFollowupDate("2026-11-28");
        assertTrue(StatusCellRenderer.isFollowupDueOrOverdue(overdue, ref));

        Lead future = createValidActiveLead();
        future.setFollowupDate("2026-12-10");
        assertFalse(StatusCellRenderer.isFollowupDueOrOverdue(future, ref));

        assertFalse(StatusCellRenderer.isFollowupDueOrOverdue(LeadStatus.WON, "2026-11-20", ref));
        assertFalse(StatusCellRenderer.isFollowupDueOrOverdue(LeadStatus.LOST, "2026-11-20", ref));
        assertTrue(LeadStatus.WON.isClosed());
        assertTrue(LeadStatus.LOST.isClosed());
        assertFalse(LeadStatus.SITE_SURVEY.isClosed());
    }
}
