package com.teknotama.crm.service;

import com.teknotama.crm.model.DocBillingStatus;
import com.teknotama.crm.model.Lead;
import com.teknotama.crm.model.LeadStatus;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Menghitung ringkasan evaluasi closing bulanan/tahunan (BR-05, SRS.TCRM.01-020),
 * proyek Won dengan status dokumentasi belum selesai, serta peringkat alasan kendala
 * dari daftar prospek B2B PT Teknotama Prakarsa Mulia.
 */
public class ClosingEvaluator {

    public record EvaluationSummary(
            int totalLeads,
            int wonCount,
            int lostCount,
            int activeCount,
            double closingRatePercent,
            int wonWaitingDocsCount,
            List<Lead> wonIncompleteDocsLeads,
            Map<String, Long> blockerCounts
    ) {
    }

    /**
     * Menghasilkan evaluasi closing berdasarkan awalan periode ({@code "YYYY-MM"}, {@code "YYYY"},
     * atau {@code null}/kosong/{@code "ALL"} untuk semua periode) sesuai SDD 5.2.2.3.1.
     */
    public EvaluationSummary evaluateByPeriod(List<Lead> leads, String periodPrefix) {
        if (leads == null || leads.isEmpty()) {
            return new EvaluationSummary(0, 0, 0, 0, 0.0, 0, List.of(), Collections.emptyMap());
        }

        String normalizedPrefix = (periodPrefix == null || periodPrefix.isBlank() || "ALL".equalsIgnoreCase(periodPrefix.trim()))
                ? null
                : periodPrefix.trim();

        List<Lead> filtered = leads.stream()
                .filter(lead -> matchesPeriodPrefix(lead, normalizedPrefix))
                .toList();

        int total = filtered.size();
        int won = 0;
        int lost = 0;
        int active = 0;
        List<Lead> incompleteDocWonLeads = new ArrayList<>();
        Map<String, Long> rawBlockers = new LinkedHashMap<>();

        for (Lead lead : filtered) {
            LeadStatus status = lead.getStatus();
            if (status == LeadStatus.WON) {
                won++;
                DocBillingStatus docStatus = lead.getDocStatus();
                if (docStatus == null
                        || docStatus == DocBillingStatus.MENUNGGU_DOK
                        || docStatus == DocBillingStatus.BELUM_ADA) {
                    incompleteDocWonLeads.add(lead);
                }
            } else if (status == LeadStatus.LOST) {
                lost++;
            } else {
                active++;
            }

            String reason = lead.getBlockerReason() == null ? "" : lead.getBlockerReason().trim();
            if (!reason.isEmpty() && !"Tidak Ada Kendala".equalsIgnoreCase(reason)) {
                rawBlockers.merge(reason, 1L, Long::sum);
            }
        }

        double rate = calculateClosingRate(won, lost);

        Map<String, Long> sortedBlockers = rawBlockers.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));

        return new EvaluationSummary(
                total,
                won,
                lost,
                active,
                rate,
                incompleteDocWonLeads.size(),
                Collections.unmodifiableList(incompleteDocWonLeads),
                sortedBlockers
        );
    }

    /**
     * Menghitung Closing Rate (%) secara deterministik oleh Java sesuai BR-05
     * (menghasilkan 0.0 apabila penyebut {@code won + lost} bernilai 0).
     */
    public static double calculateClosingRate(int won, int lost) {
        int closed = won + lost;
        return closed <= 0 ? 0.0 : (won * 100.0) / closed;
    }

    /**
     * Menyaring daftar prospek sesuai pilihan Tahun dan Bulan (untuk evaluasi deterministik maupun input AI #2).
     */
    public List<Lead> filterByPeriod(List<Lead> leads, Integer year, Integer month) {
        if (leads == null || leads.isEmpty()) {
            return List.of();
        }
        if (year == null && month == null) {
            return leads;
        }
        if (year != null && month == null) {
            String prefix = String.valueOf(year);
            return leads.stream().filter(l -> matchesPeriodPrefix(l, prefix)).toList();
        }
        if (year != null) {
            String prefix = String.format("%04d-%02d", year, month);
            return leads.stream().filter(l -> matchesPeriodPrefix(l, prefix)).toList();
        }
        return leads.stream()
                .filter(l -> {
                    YearMonth ym = resolvePeriod(l);
                    return ym != null && ym.getMonthValue() == month;
                })
                .toList();
    }

    /**
     * Menghasilkan evaluasi closing untuk kombinasi filter tahun dan bulan opsional.
     */
    public EvaluationSummary evaluate(List<Lead> leads, Integer year, Integer month) {
        if (year == null && month == null) {
            return evaluateByPeriod(leads, null);
        }
        if (year != null && month == null) {
            return evaluateByPeriod(leads, String.valueOf(year));
        }
        if (year != null) {
            return evaluateByPeriod(leads, String.format("%04d-%02d", year, month));
        }
        // Filter bulan lintas semua tahun
        if (leads == null || leads.isEmpty()) {
            return new EvaluationSummary(0, 0, 0, 0, 0.0, 0, List.of(), Collections.emptyMap());
        }
        List<Lead> monthMatched = leads.stream()
                .filter(lead -> {
                    YearMonth ym = resolvePeriod(lead);
                    return ym != null && ym.getMonthValue() == month;
                })
                .toList();
        return evaluateByPeriod(monthMatched, null);
    }

    /**
     * Mengumpulkan daftar tahun unik yang tersedia pada data prospek (plus tahun berjalan).
     */
    public Set<Integer> extractAvailableYears(List<Lead> leads) {
        Set<Integer> years = new TreeSet<>(Collections.reverseOrder());
        years.add(LocalDate.now().getYear());
        if (leads != null) {
            for (Lead lead : leads) {
                YearMonth ym = resolvePeriod(lead);
                if (ym != null) {
                    years.add(ym.getYear());
                }
            }
        }
        return years;
    }

    private boolean matchesPeriodPrefix(Lead lead, String prefix) {
        if (prefix == null) {
            return true;
        }
        String rawDate = resolveRawDate(lead);
        if (rawDate == null) {
            return false;
        }
        return rawDate.startsWith(prefix);
    }

    private YearMonth resolvePeriod(Lead lead) {
        String rawDate = resolveRawDate(lead);
        if (rawDate == null || rawDate.length() < 7) {
            return null;
        }
        try {
            return YearMonth.parse(rawDate.substring(0, 7));
        } catch (Exception ex) {
            return null;
        }
    }

    private String resolveRawDate(Lead lead) {
        if (lead.getCreatedAt() != null && lead.getCreatedAt().trim().length() >= 7) {
            return lead.getCreatedAt().trim();
        }
        if (lead.getFollowupDate() != null && lead.getFollowupDate().trim().length() >= 7) {
            return lead.getFollowupDate().trim();
        }
        return null;
    }
}
