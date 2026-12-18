package com.teknotama.crm.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.teknotama.crm.config.ConfigLoader;
import com.teknotama.crm.model.BlockerInsight;
import com.teknotama.crm.model.BlockerInsight.BlockerCluster;
import com.teknotama.crm.model.FollowupLog;
import com.teknotama.crm.model.FollowupSuggestion;
import com.teknotama.crm.model.Lead;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Layanan orkestrasi 2 fitur kecerdasan buatan berbasis Google Gemini API (HTTPS 443, Java 17 HttpClient + Gson):
 * <ol>
 *     <li>AI #1 Follow-Up Assistant (SRS.TCRM.01-020): Ringkasan handover 2 kalimat &amp; draf pesan WA/Email siap salin.</li>
 *     <li>AI #2 Blocker &amp; Closing Insight (SRS.TCRM.01-023): Pengelompokan semantik alasan kendala &amp; 3 rekomendasi aksi.</li>
 * </ol>
 * Menerapkan aturan BR-06 (Human-in-the-Loop) dan NFR.TCRM.01-003 (Graceful Degradation bila offline/kuota habis).
 */
public class GeminiAiService {

    private static final String GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/";
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(15);

    private final String apiKey;
    private final String endpointUrl;
    private final Duration timeout;
    private final HttpClient httpClient;
    private final Gson gson = new Gson();

    public GeminiAiService(ConfigLoader configLoader) {
        this(
                configLoader != null ? configLoader.getGeminiApiKey().orElse("") : "",
                GEMINI_BASE_URL + (configLoader != null ? configLoader.getGeminiModel() : ConfigLoader.DEFAULT_GEMINI_MODEL) + ":generateContent",
                DEFAULT_TIMEOUT
        );
    }

    public GeminiAiService(String apiKey, String endpointUrl, Duration timeout) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.endpointUrl = endpointUrl;
        this.timeout = timeout != null ? timeout : DEFAULT_TIMEOUT;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(this.timeout)
                .build();
    }

    public boolean isConfigured() {
        return !apiKey.isEmpty() && !apiKey.startsWith("YOUR_");
    }

    /**
     * Fitur AI #1 (SRS.TCRM.01-020): Menghasilkan ringkasan konteks 2 kalimat lintas anggota tim serta
     * draf pesan WhatsApp dan Email siap salin (BR-06 Human-in-the-Loop).
     */
    public FollowupSuggestion generateFollowupDraft(Lead lead, List<FollowupLog> logs) {
        if (lead == null) {
            return new FollowupSuggestion(
                    "Tidak ada prospek yang dipilih.",
                    "",
                    "",
                    false,
                    "Pilih satu prospek terlebih dahulu."
            );
        }

        if (!isConfigured()) {
            return buildFallbackFollowup(
                    lead,
                    logs,
                    "GEMINI_API_KEY belum diisi pada config.properties. Menampilkan draf template manual (mode cadangan)."
            );
        }

        String prompt = buildFollowupPrompt(lead, logs);
        try {
            String jsonText = callGeminiJson(prompt);
            JsonObject obj = JsonParser.parseString(stripCodeFences(jsonText)).getAsJsonObject();
            String summary = getStringOrFallback(obj, "executiveSummary", buildDeterministicSummary(lead, logs));
            String waDraft = getStringOrFallback(obj, "whatsappDraft", buildTemplateWhatsapp(lead));
            String emailDraft = getStringOrFallback(obj, "emailDraft", buildTemplateEmail(lead));
            return new FollowupSuggestion(
                    summary,
                    waDraft,
                    emailDraft,
                    true,
                    "Saran berhasil dibuat oleh Gemini AI. Silakan tinjau sebelum dikirim manual (BR-06)."
            );
        } catch (HttpTimeoutException ex) {
            return buildFallbackFollowup(
                    lead,
                    logs,
                    "Permintaan ke Gemini API melewati batas waktu 15 detik. Menampilkan template manual (NFR.TCRM.01-003)."
            );
        } catch (GeminiHttpException ex) {
            return buildFallbackFollowup(
                    lead,
                    logs,
                    "Gemini API mengembalikan status HTTP " + ex.statusCode + " (kuota/kredensial/jaringan). Menampilkan template manual."
            );
        } catch (Exception ex) {
            return buildFallbackFollowup(
                    lead,
                    logs,
                    "Layanan Gemini AI sedang tidak dapat dihubungi (" + simplifyError(ex) + "). Menampilkan template manual."
            );
        }
    }

    /**
     * Fitur AI #2 (SRS.TCRM.01-023): Mengelompokkan catatan kendala kunjungan/closing periode terpilih
     * secara semantik dan merumuskan 3 rekomendasi aksi strategis tanpa mengubah angka deterministik (BR-05).
     */
    public BlockerInsight analyzeBlockers(List<Lead> leads, String periodLabel) {
        String safePeriod = (periodLabel == null || periodLabel.isBlank()) ? "Semua Periode" : periodLabel.trim();
        List<String> blockerEntries = new ArrayList<>();
        if (leads != null) {
            for (Lead lead : leads) {
                String reason = lead.getBlockerReason() == null ? "" : lead.getBlockerReason().trim();
                if (!reason.isEmpty() && !"Tidak Ada Kendala".equalsIgnoreCase(reason)) {
                    String status = lead.getStatus() != null ? lead.getStatus().getLabel() : "-";
                    String category = lead.getServiceCategory() != null ? lead.getServiceCategory().getLabel() : "-";
                    blockerEntries.add("- [" + status + " | " + category + "] " + truncate(reason, 200));
                }
            }
        }

        if (blockerEntries.isEmpty()) {
            return new BlockerInsight(
                    List.of(),
                    List.of(),
                    false,
                    "Belum ada catatan kendala pada periode " + safePeriod + " untuk dianalisis."
            );
        }

        if (!isConfigured()) {
            return new BlockerInsight(
                    List.of(),
                    List.of(),
                    false,
                    "GEMINI_API_KEY belum diisi pada config.properties. Rekap kendala deterministik tetap tersedia pada tab utama."
            );
        }

        String prompt = buildBlockerPrompt(blockerEntries, safePeriod);
        try {
            String jsonText = callGeminiJson(prompt);
            JsonObject obj = JsonParser.parseString(stripCodeFences(jsonText)).getAsJsonObject();

            List<BlockerCluster> clusters = new ArrayList<>();
            if (obj.has("clusters") && obj.get("clusters").isJsonArray()) {
                for (JsonElement el : obj.getAsJsonArray("clusters")) {
                    if (!el.isJsonObject()) {
                        continue;
                    }
                    JsonObject cObj = el.getAsJsonObject();
                    String category = getStringOrFallback(cObj, "category", "Lainnya");
                    int count = cObj.has("count") && cObj.get("count").isJsonPrimitive() ? cObj.get("count").getAsInt() : 0;
                    String percentage = getStringOrFallback(cObj, "percentage", "-");
                    String summary = getStringOrFallback(cObj, "summary", "-");
                    clusters.add(new BlockerCluster(category, count, percentage, summary));
                }
            }

            List<String> recommendations = new ArrayList<>();
            if (obj.has("recommendations") && obj.get("recommendations").isJsonArray()) {
                for (JsonElement el : obj.getAsJsonArray("recommendations")) {
                    if (el.isJsonPrimitive()) {
                        String rec = el.getAsString().trim();
                        if (!rec.isEmpty()) {
                            recommendations.add(rec);
                        }
                    }
                }
            }

            if (clusters.isEmpty() && recommendations.isEmpty()) {
                return new BlockerInsight(
                        List.of(),
                        List.of(),
                        false,
                        "Respons Gemini AI tidak memuat klaster kendala. Rekap deterministik tetap dapat dipakai."
                );
            }

            return new BlockerInsight(
                    List.copyOf(clusters),
                    List.copyOf(recommendations),
                    true,
                    "Analisis semantik selesai untuk " + blockerEntries.size() + " catatan kendala pada periode " + safePeriod + "."
            );
        } catch (HttpTimeoutException ex) {
            return new BlockerInsight(
                    List.of(),
                    List.of(),
                    false,
                    "Permintaan ke Gemini API timeout (15 detik). Angka evaluasi deterministik tetap utuh pada tab lain."
            );
        } catch (GeminiHttpException ex) {
            return new BlockerInsight(
                    List.of(),
                    List.of(),
                    false,
                    "Gemini API mengembalikan HTTP " + ex.statusCode + ". Angka evaluasi deterministik tetap utuh pada tab lain."
            );
        } catch (Exception ex) {
            return new BlockerInsight(
                    List.of(),
                    List.of(),
                    false,
                    "Analisis AI tidak tersedia (" + simplifyError(ex) + "). Rekap kendala deterministik tetap dapat dilihat."
            );
        }
    }

    private String callGeminiJson(String promptText) throws IOException, InterruptedException, GeminiHttpException {
        JsonObject part = new JsonObject();
        part.addProperty("text", promptText);

        JsonArray parts = new JsonArray();
        parts.add(part);

        JsonObject content = new JsonObject();
        content.add("parts", parts);

        JsonArray contents = new JsonArray();
        contents.add(content);

        JsonObject genConfig = new JsonObject();
        genConfig.addProperty("responseMimeType", "application/json");
        genConfig.addProperty("temperature", 0.3);

        JsonObject payload = new JsonObject();
        payload.add("contents", contents);
        payload.add("generationConfig", genConfig);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpointUrl))
                .timeout(timeout)
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(payload), StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new GeminiHttpException(response.statusCode(), response.body());
        }
        return extractCandidateText(response.body());
    }

    private String extractCandidateText(String responseBody) {
        JsonObject root = JsonParser.parseString(responseBody).getAsJsonObject();
        JsonArray candidates = root.getAsJsonArray("candidates");
        if (candidates == null || candidates.isEmpty()) {
            throw new IllegalStateException("Respons Gemini tidak memiliki candidates.");
        }
        JsonObject firstCandidate = candidates.get(0).getAsJsonObject();
        JsonObject content = firstCandidate.getAsJsonObject("content");
        JsonArray parts = content.getAsJsonArray("parts");
        if (parts == null || parts.isEmpty()) {
            throw new IllegalStateException("Respons Gemini tidak memiliki parts teks.");
        }
        String fallbackText = null;
        for (JsonElement el : parts) {
            if (!el.isJsonObject()) {
                continue;
            }
            JsonObject partObj = el.getAsJsonObject();
            if (!partObj.has("text") || !partObj.get("text").isJsonPrimitive()) {
                continue;
            }
            String text = partObj.get("text").getAsString();
            boolean isThought = partObj.has("thought")
                    && partObj.get("thought").isJsonPrimitive()
                    && partObj.get("thought").getAsBoolean();
            if (!isThought) {
                return text;
            }
            fallbackText = text;
        }
        if (fallbackText != null) {
            return fallbackText;
        }
        throw new IllegalStateException("Respons Gemini tidak memiliki bagian teks jawaban.");
    }

    private String buildFollowupPrompt(Lead lead, List<FollowupLog> logs) {
        StringBuilder logsText = new StringBuilder();
        if (logs != null && !logs.isEmpty()) {
            int limit = Math.min(logs.size(), 15);
            for (int i = 0; i < limit; i++) {
                logsText.append("- ").append(truncate(logs.get(i).formatTimelineEntry(), 280)).append('\n');
            }
        } else if (lead.getSalesNotes() != null && !lead.getSalesNotes().isBlank()) {
            logsText.append(truncate(lead.getSalesNotes().trim(), 600)).append('\n');
        } else {
            logsText.append("- Belum ada catatan follow-up terdahulu.\n");
        }

        return """
                Anda adalah asisten tim Marketing B2B PT Teknotama Prakarsa Mulia (layanan infrastruktur jaringan internet, hotspot/Wi-Fi, server, firewall, CCTV, Managed IT).
                Susun bantuan follow-up profesional berbahasa Indonesia untuk data prospek berikut agar anggota tim yang melanjutkan tidak mengulang pertanyaan ke klien.

                Data Prospek:
                - Perusahaan: %s
                - Nama PIC: %s
                - Lokasi Proyek: %s
                - Kategori Layanan: %s
                - Status Pipeline: %s
                - Jadwal Follow-Up: %s
                - Kebutuhan BOQ: %s
                - Kendala Kunjungan: %s
                - PIC Sales Pemilik: %s
                - Terakhir Diubah Oleh: %s
                - Riwayat Log Komunikasi Kronologis:
                %s

                Kembalikan HANYA objek JSON valid dengan tiga kunci persis berikut:
                {
                  "executiveSummary": "Ringkasan eksekutif tepat 2 kalimat tentang posisi terakhir prospek dan fokus tindak lanjut berikutnya.",
                  "whatsappDraft": "Draf pesan WhatsApp singkat, sopan, personal, menyebut konteks terakhir tanpa mengulang pertanyaan dasar.",
                  "emailDraft": "Draf email follow-up formal lengkap dengan baris Subjek: ... di awal."
                }
                """.formatted(
                safeVal(lead.getCompanyName()),
                safeVal(lead.getPicName()),
                safeVal(lead.getLocation()),
                lead.getServiceCategory() != null ? lead.getServiceCategory().getLabel() : "-",
                lead.getStatus() != null ? lead.getStatus().getLabel() : "-",
                safeVal(lead.getFollowupDate()),
                truncate(safeVal(lead.getBoqSummary()), 400),
                truncate(safeVal(lead.getBlockerReason()), 300),
                safeVal(lead.getAssignedToName()),
                safeVal(lead.getUpdatedByName()),
                logsText
        );
    }

    private String buildBlockerPrompt(List<String> blockerEntries, String periodLabel) {
        return """
                Anda adalah analis strategi penjualan B2B PT Teknotama Prakarsa Mulia (layanan jaringan internet, hotspot/Wi-Fi, CCTV, server & firewall).
                Kelompokkan daftar catatan kendala prospek berikut untuk periode "%s" ke dalam klaster tema semantik (misalnya Harga/Budget, Jadwal/Respons PIC, Teknis Lokasi/Site, Kompetitor, atau Administrasi), hitung jumlah dan persentase masing-masing klaster dari total %d entri kendala, lalu rumuskan tepat 3 rekomendasi aksi konkret untuk meningkatkan closing rate bulan berikutnya.

                Daftar Kendala Aktual:
                %s

                Kembalikan HANYA objek JSON valid dengan struktur persis berikut:
                {
                  "clusters": [
                    {
                      "category": "Nama Klaster",
                      "count": 1,
                      "percentage": "50%%",
                      "summary": "Penjelasan pola kendala pada klaster ini dalam 1 kalimat."
                    }
                  ],
                  "recommendations": [
                    "Rekomendasi aksi 1...",
                    "Rekomendasi aksi 2...",
                    "Rekomendasi aksi 3..."
                  ]
                }
                """.formatted(periodLabel, blockerEntries.size(), String.join("\n", blockerEntries));
    }

    private FollowupSuggestion buildFallbackFollowup(Lead lead, List<FollowupLog> logs, String reason) {
        return new FollowupSuggestion(
                buildDeterministicSummary(lead, logs),
                buildTemplateWhatsapp(lead),
                buildTemplateEmail(lead),
                false,
                reason
        );
    }

    private String buildDeterministicSummary(Lead lead, List<FollowupLog> logs) {
        String company = safeVal(lead.getCompanyName());
        String status = lead.getStatus() != null ? lead.getStatus().getLabel() : "New Lead";
        String latestNote = "belum ada log kunjungan tercatat";
        if (logs != null && !logs.isEmpty()) {
            latestNote = truncate(logs.get(0).formatTimelineEntry(), 140);
        } else if (lead.getSalesNotes() != null && !lead.getSalesNotes().isBlank()) {
            latestNote = truncate(lead.getSalesNotes().trim(), 140);
        }
        String blocker = (lead.getBlockerReason() != null && !lead.getBlockerReason().isBlank())
                ? " Kendala tercatat: " + lead.getBlockerReason().trim() + "."
                : " Tidak ada kendala khusus tercatat.";
        return "Prospek " + company + " saat ini berada pada tahap " + status
                + " dengan catatan terakhir: " + latestNote + "." + blocker;
    }

    private String buildTemplateWhatsapp(Lead lead) {
        String pic = (lead.getPicName() != null && !lead.getPicName().isBlank()) ? "Bapak/Ibu " + lead.getPicName().trim() : "Bapak/Ibu";
        String company = safeVal(lead.getCompanyName());
        String service = lead.getServiceCategory() != null ? lead.getServiceCategory().getLabel() : "layanan infrastruktur IT";
        String status = lead.getStatus() != null ? lead.getStatus().getLabel() : "diskusi awal";
        return "Selamat pagi " + pic + ", saya dari Tim Marketing PT Teknotama Prakarsa Mulia.\n"
                + "Menindaklanjuti progres tahap " + status + " terkait kebutuhan " + service + " untuk " + company
                + ", apakah ada informasi tambahan atau jadwal lanjutan yang dapat kami bantu koordinasikan minggu ini? Terima kasih.";
    }

    private String buildTemplateEmail(Lead lead) {
        String pic = (lead.getPicName() != null && !lead.getPicName().isBlank()) ? "Bapak/Ibu " + lead.getPicName().trim() : "Bapak/Ibu";
        String company = safeVal(lead.getCompanyName());
        String service = lead.getServiceCategory() != null ? lead.getServiceCategory().getLabel() : "infrastruktur jaringan & IT";
        String boq = (lead.getBoqSummary() != null && !lead.getBoqSummary().isBlank())
                ? "\nRingkasan kebutuhan yang kami catat: " + lead.getBoqSummary().trim() + "\n"
                : "";
        return "Subjek: Tindak Lanjut Rencana Proyek " + service + " — " + company + "\n\n"
                + "Yth. " + pic + ",\n"
                + company + "\n\n"
                + "Dengan hormat,\n"
                + "Kami dari Tim Marketing PT Teknotama Prakarsa Mulia bermaksud menindaklanjuti pembahasan kebutuhan "
                + service + " untuk proyek di " + company + "." + boq + "\n"
                + "Mohon kesediaan Bapak/Ibu untuk menginformasikan perkembangan terbaru atau waktu yang sesuai untuk diskusi teknis / jadwal lanjutan.\n\n"
                + "Hormat kami,\nTim Marketing PT Teknotama Prakarsa Mulia";
    }

    private static String stripCodeFences(String raw) {
        if (raw == null) {
            return "{}";
        }
        String trimmed = raw.trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            if (firstNewline >= 0) {
                trimmed = trimmed.substring(firstNewline + 1);
            }
            if (trimmed.endsWith("```")) {
                trimmed = trimmed.substring(0, trimmed.length() - 3);
            }
        }
        return trimmed.trim();
    }

    private static String getStringOrFallback(JsonObject obj, String key, String fallback) {
        if (obj != null && obj.has(key) && obj.get(key).isJsonPrimitive()) {
            String val = obj.get(key).getAsString().trim();
            if (!val.isEmpty()) {
                return val;
            }
        }
        return fallback;
    }

    private static String safeVal(String s) {
        return (s == null || s.isBlank()) ? "-" : s.trim();
    }

    private static String truncate(String s, int maxLen) {
        if (s == null || s.length() <= maxLen) {
            return s == null ? "" : s;
        }
        return s.substring(0, maxLen) + "...";
    }

    private static String simplifyError(Exception ex) {
        String msg = ex.getMessage();
        if (msg == null || msg.isBlank()) {
            return ex.getClass().getSimpleName();
        }
        return truncate(msg.replace('\n', ' ').trim(), 120);
    }

    private static final class GeminiHttpException extends Exception {
        final int statusCode;

        GeminiHttpException(int statusCode, String body) {
            super("HTTP " + statusCode + ": " + body);
            this.statusCode = statusCode;
        }
    }
}
