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
 * <h2>Layanan Evaluasi Closing Deterministik Bulanan &amp; Tahunan ({@code BR-05})</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 2 — Deterministic Analytics Service ({@code com.teknotama.crm.service}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-006} (pantau kesiapan dokumen proyek Won), {@code UR.TCRM.01-009} (evaluasi closing bulanan/tahunan).</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-023}, Aturan Bisnis {@code BR-05} (perhitungan angka wajib dilakukan deterministik oleh Java, bukan oleh LLM), {@code UC-08}.</li>
 *     <li><b>Traceability SDD:</b> Section 5.2.2.3 ({@code ClosingEvaluator}), Section 9 (pemisahan deterministik vs semantik AI).</li>
 *     <li><b>Sintaks &amp; Konsep Java Kunci:</b>
 *         <ul>
 *             <li>{@code public record EvaluationSummary} sebagai objek ringkasan immutable.</li>
 *             <li>Java Stream API ({@code filter(...).toList()}) untuk penyaringan periode tanpa memodifikasi daftar asli.</li>
 *             <li>{@code Map.merge(reason, 1L, Long::sum)} untuk menghitung frekuensi alasan kendala secara ringkas.</li>
 *             <li>{@code LinkedHashMap::new} di akhir sorting {@code Map} untuk menjaga urutan frekuensi kendala terbanyak di atas.</li>
 *             <li>{@code TreeSet&lt;Integer&gt;(Collections.reverseOrder())} untuk daftar tahun unik terurut menurun di dropdown.</li>
 *         </ul>
 *     </li>
 * </ul>
 */
public class ClosingEvaluator {

    /**
     * Hasil rekap deterministik per periode: total prospek, deal Won, gagal Lost, masih aktif,
     * persentase Closing Rate, daftar proyek Won dengan dokumentasi belum siap, serta peta frekuensi kendala.
     */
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
     * atau {@code null}/kosong/{@code "ALL"} untuk semua periode) sesuai SDD Section 5.2.2.3.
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
                // Proyek Won namun dokumentasi lapangan masih "Belum Ada" atau "Menunggu Dokumentasi" disorot agar segera ditagih.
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

            // Kumpulkan frekuensi alasan kendala non-kosong untuk peringkat rekap manual.
            String reason = lead.getBlockerReason() == null ? "" : lead.getBlockerReason().trim();
            if (!reason.isEmpty() && !"Tidak Ada Kendala".equalsIgnoreCase(reason)) {
                rawBlockers.merge(reason, 1L, Long::sum);
            }
        }

        double rate = calculateClosingRate(won, lost);

        // Urutkan peta kendala dari frekuensi terbanyak -> terkecil; LinkedHashMap menjaga urutan hasil sort.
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
     * Menghitung Closing Rate (%) secara deterministik oleh Java sesuai aturan {@code BR-05}:
     * {@code Won / (Won + Lost) * 100}, menghasilkan {@code 0.0} apabila penyebut bernilai 0 (cegah division by zero).
     */
    public static double calculateClosingRate(int won, int lost) {
        int closed = won + lost;
        return closed <= 0 ? 0.0 : (won * 100.0) / closed;
    }

    /**
     * Menyaring daftar prospek sesuai pilihan Tahun dan Bulan (dipakai oleh evaluasi deterministik maupun input AI #2).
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
     * Menghasilkan evaluasi closing untuk kombinasi filter tahun dan bulan opsional pada dialog UI.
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
     * Mengumpulkan daftar tahun unik yang tersedia pada data prospek (plus tahun berjalan) terurut terbaru dulu.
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

    // Prioritaskan tanggal pencatatan (createdAt); jika kosong, fallback ke followupDate.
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
