package com.teknotama.crm.service;

import com.teknotama.crm.model.DocBillingStatus;
import com.teknotama.crm.model.Lead;
import com.teknotama.crm.model.LeadStatus;
import com.teknotama.crm.model.ServiceCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Whitebox unit test untuk {@link ClosingEvaluator} (BR-05, SRS.TCRM.01-023).
 */
class ClosingEvaluatorTest {

    private ClosingEvaluator evaluator;

    @BeforeEach
    void setUp() {
        evaluator = new ClosingEvaluator();
    }

    private Lead makeLead(String company, LeadStatus status, String createdAt, String blocker, DocBillingStatus docStatus) {
        Lead l = new Lead();
        l.setCompanyName(company);
        l.setServiceCategory(ServiceCategory.FIBER_LAN);
        l.setStatus(status);
        l.setCreatedAt(createdAt);
        l.setBlockerReason(blocker);
        l.setDocStatus(docStatus);
        return l;
    }

    @Test
    void evaluateByPeriodShouldFilterMonthlyYearlyAllAndCalculateClosingRate() {
        List<Lead> leads = List.of(
                makeLead("PT A", LeadStatus.WON, "2026-11-10 09:00:00", "Tidak Ada Kendala", DocBillingStatus.MENUNGGU_DOK),
                makeLead("PT B", LeadStatus.LOST, "2026-11-15 10:00:00", "Harga Penawaran Belum Cocok", DocBillingStatus.BELUM_ADA),
                makeLead("PT C", LeadStatus.WON, "2026-12-01 11:00:00", "", DocBillingStatus.BELUM_ADA),
                makeLead("PT D", LeadStatus.WON, "2026-12-02 12:00:00", "", DocBillingStatus.SIAP_TAGIH),
                makeLead("PT E", LeadStatus.LOST, "2026-12-03 13:00:00", "Harga Penawaran Belum Cocok", DocBillingStatus.BELUM_ADA),
                makeLead("PT F", LeadStatus.SITE_SURVEY, "2026-12-04 14:00:00", "Kendala Teknis Lokasi / Site Survey", DocBillingStatus.BELUM_ADA),
                makeLead("PT Lama", LeadStatus.WON, "2025-09-01 08:00:00", "", DocBillingStatus.SUDAH_DITAGIH)
        );

        // Filter Bulanan: 2026-12 -> 2 Won, 1 Lost, 1 Active -> rate = 2 / 3 * 100 = 66.666...%
        ClosingEvaluator.EvaluationSummary dec2026 = evaluator.evaluateByPeriod(leads, "2026-12");
        assertEquals(4, dec2026.totalLeads());
        assertEquals(2, dec2026.wonCount());
        assertEquals(1, dec2026.lostCount());
        assertEquals(1, dec2026.activeCount());
        assertEquals(66.666, dec2026.closingRatePercent(), 0.01);
        assertEquals(1, dec2026.wonWaitingDocsCount());
        assertEquals("PT C", dec2026.wonIncompleteDocsLeads().get(0).getCompanyName());

        // Filter Tahunan: 2026 -> 3 Won, 2 Lost, 1 Active -> rate = 60.0%, 2 Won dok belum selesai (PT A & PT C)
        ClosingEvaluator.EvaluationSummary year2026 = evaluator.evaluateByPeriod(leads, "2026");
        assertEquals(6, year2026.totalLeads());
        assertEquals(3, year2026.wonCount());
        assertEquals(2, year2026.lostCount());
        assertEquals(60.0, year2026.closingRatePercent(), 0.01);
        assertEquals(2, year2026.wonWaitingDocsCount());

        // Cek peringkat kendala terbanyak (Harga Penawaran Belum Cocok = 2, Kendala Teknis = 1)
        List<String> rankedKeys = new ArrayList<>(year2026.blockerCounts().keySet());
        assertEquals("Harga Penawaran Belum Cocok", rankedKeys.get(0));
        assertEquals(2L, year2026.blockerCounts().get("Harga Penawaran Belum Cocok"));
        assertEquals(1L, year2026.blockerCounts().get("Kendala Teknis Lokasi / Site Survey"));

        // Filter Semua Periode
        ClosingEvaluator.EvaluationSummary all = evaluator.evaluateByPeriod(leads, null);
        assertEquals(7, all.totalLeads());
        assertEquals(4, all.wonCount());
        assertEquals(4, evaluator.filterByPeriod(leads, 2026, 12).size());
        assertEquals(6, evaluator.filterByPeriod(leads, 2026, null).size());
    }

    @Test
    void closingRateShouldBeZeroWhenNoClosedLeadsExist() {
        List<Lead> leads = List.of(
                makeLead("PT Aktif 1", LeadStatus.NEW_LEAD, "2026-12-01 09:00:00", "", DocBillingStatus.BELUM_ADA),
                makeLead("PT Aktif 2", LeadStatus.QUOTATION, "2026-12-02 09:00:00", "Menunggu Keputusan / Budget Klien", DocBillingStatus.BELUM_ADA)
        );
        ClosingEvaluator.EvaluationSummary summary = evaluator.evaluateByPeriod(leads, "2026-12");
        assertEquals(0, summary.wonCount());
        assertEquals(0, summary.lostCount());
        assertEquals(2, summary.activeCount());
        assertEquals(0.0, summary.closingRatePercent(), 0.001);
        assertEquals(0, summary.wonWaitingDocsCount());
        assertEquals(0.0, ClosingEvaluator.calculateClosingRate(0, 0), 0.001);
        assertEquals(75.0, ClosingEvaluator.calculateClosingRate(3, 1), 0.001);
    }

    @Test
    void emptyOrNullLeadsShouldReturnZeroMetrics() {
        ClosingEvaluator.EvaluationSummary emptySummary = evaluator.evaluateByPeriod(List.of(), "2026");
        assertEquals(0, emptySummary.totalLeads());
        assertEquals(0.0, emptySummary.closingRatePercent(), 0.001);
        assertTrue(emptySummary.blockerCounts().isEmpty());
        assertTrue(emptySummary.wonIncompleteDocsLeads().isEmpty());

        ClosingEvaluator.EvaluationSummary nullSummary = evaluator.evaluateByPeriod(null, null);
        assertEquals(0, nullSummary.totalLeads());
    }
}
