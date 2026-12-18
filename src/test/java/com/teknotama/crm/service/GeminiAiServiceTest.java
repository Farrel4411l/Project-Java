package com.teknotama.crm.service;

import com.sun.net.httpserver.HttpServer;
import com.teknotama.crm.model.BlockerInsight;
import com.teknotama.crm.model.FollowupLog;
import com.teknotama.crm.model.FollowupSuggestion;
import com.teknotama.crm.model.Lead;
import com.teknotama.crm.model.LeadStatus;
import com.teknotama.crm.model.ServiceCategory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Whitebox &amp; mock-HTTP integration test untuk {@link GeminiAiService}
 * (AI #1 Follow-Up Assistant, AI #2 Blocker Insight, dan Graceful Degradation NFR.TCRM.01-003)
 * tanpa memerlukan akses internet atau API Key sungguhan.
 */
class GeminiAiServiceTest {

    private HttpServer server;

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    private String startMockGeminiServer(int statusCode, String responseJson, AtomicReference<String> capturedBody) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/generateContent", exchange -> {
            byte[] reqBytes = exchange.getRequestBody().readAllBytes();
            if (capturedBody != null) {
                capturedBody.set(new String(reqBytes, StandardCharsets.UTF_8));
            }
            byte[] respBytes = responseJson.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
            exchange.sendResponseHeaders(statusCode, respBytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(respBytes);
            }
        });
        server.start();
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/generateContent";
    }

    private Lead sampleLead(String company, String blocker) {
        Lead lead = new Lead();
        lead.setId(1L);
        lead.setCompanyName(company);
        lead.setPicName("Ibu Rita");
        lead.setEmail("rita@klien.co.id");
        lead.setWhatsapp("081234567890");
        lead.setLocation("Ciawi, Bogor");
        lead.setServiceCategory(ServiceCategory.ENTERPRISE_WIFI);
        lead.setStatus(LeadStatus.QUOTATION);
        lead.setFollowupDate("2026-12-20");
        lead.setBoqSummary("15 titik AP Wi-Fi 6");
        lead.setBlockerReason(blocker);
        lead.setAssignedToName("Pak Bram Bravo");
        lead.setUpdatedByName("Tim Marketing B");
        return lead;
    }

    @Test
    void generateFollowupDraftShouldParseMockGeminiResponseAndIncludeLogsInPrompt() throws IOException {
        AtomicReference<String> capturedBody = new AtomicReference<>();
        String geminiPayload = """
                {
                  "candidates": [
                    {
                      "content": {
                        "parts": [
                          {
                            "text": "```json\\n{\\"executiveSummary\\":\\"Prospek PT Adem Sari Ciawi sudah menerima penawaran 15 AP dan menunggu persetujuan direksi. Langkah berikutnya adalah konfirmasi jadwal instalasi awal.\\",\\"whatsappDraft\\":\\"Halo Ibu Rita, menindaklanjuti penawaran 15 titik Wi-Fi di Ciawi...\\",\\"emailDraft\\":\\"Subjek: Follow-Up Penawaran Wi-Fi Ciawi\\\\n\\\\nYth. Ibu Rita...\\"}\\n```"
                          }
                        ]
                      }
                    }
                  ]
                }
                """;
        String endpoint = startMockGeminiServer(200, geminiPayload, capturedBody);
        GeminiAiService service = new GeminiAiService("fake-test-key", endpoint, Duration.ofSeconds(5));

        FollowupLog log = new FollowupLog(1L, 2L, "Tim Marketing B", LocalDate.of(2026, 12, 17), "Sudah kirim revisi BOQ 15 AP.");
        FollowupSuggestion suggestion = service.generateFollowupDraft(sampleLead("PT Adem Sari Ciawi", "Menunggu persetujuan direksi"), List.of(log));

        assertTrue(suggestion.aiGenerated());
        assertTrue(suggestion.executiveSummary().contains("PT Adem Sari Ciawi"));
        assertTrue(suggestion.whatsappDraft().contains("Ibu Rita"));
        assertTrue(suggestion.emailDraft().contains("Subjek:"));
        assertTrue(capturedBody.get().contains("Tim Marketing B"));
        assertTrue(capturedBody.get().contains("Sudah kirim revisi BOQ 15 AP."));
    }

    @Test
    void generateFollowupDraftShouldSkipGeminiThinkingPartAndUseFinalAnswerPart() throws IOException {
        String geminiThinkingPayload = """
                {
                  "candidates": [
                    {
                      "content": {
                        "parts": [
                          {
                            "thought": true,
                            "text": "Menimbang konteks riwayat follow-up sebelum menyusun JSON..."
                          },
                          {
                            "text": "{\\"executiveSummary\\":\\"Prospek siap ditindaklanjuti untuk konfirmasi termin.\\",\\"whatsappDraft\\":\\"Halo Ibu Rita, berikut konfirmasi jadwal.\\",\\"emailDraft\\":\\"Subjek: Jadwal Konfirmasi\\\\n\\\\nYth. Ibu Rita...\\"}"
                          }
                        ]
                      }
                    }
                  ]
                }
                """;
        String endpoint = startMockGeminiServer(200, geminiThinkingPayload, null);
        GeminiAiService service = new GeminiAiService("fake-test-key", endpoint, Duration.ofSeconds(5));
        FollowupSuggestion suggestion = service.generateFollowupDraft(sampleLead("PT Adem Sari", ""), List.of());

        assertTrue(suggestion.aiGenerated());
        assertEquals("Prospek siap ditindaklanjuti untuk konfirmasi termin.", suggestion.executiveSummary());
        assertTrue(suggestion.whatsappDraft().contains("Ibu Rita"));
    }

    @Test
    void generateFollowupDraftShouldGracefullyFallbackWhenApiKeyMissingOrHttpError() throws IOException {
        GeminiAiService unconfigured = new GeminiAiService("", "http://127.0.0.1:1/unused", Duration.ofSeconds(2));
        Lead lead = sampleLead("CV Nusantara", "Harga Penawaran Belum Cocok");
        FollowupSuggestion offlineResult = unconfigured.generateFollowupDraft(lead, List.of());

        assertFalse(offlineResult.aiGenerated());
        assertTrue(offlineResult.statusMessage().contains("GEMINI_API_KEY"));
        assertTrue(offlineResult.executiveSummary().contains("CV Nusantara"));
        assertTrue(offlineResult.whatsappDraft().contains("CV Nusantara"));
        assertTrue(offlineResult.emailDraft().contains("Subjek:"));

        String endpoint429 = startMockGeminiServer(429, "{\"error\":\"rate limit\"}", null);
        GeminiAiService rateLimited = new GeminiAiService("fake-key", endpoint429, Duration.ofSeconds(5));
        FollowupSuggestion httpErrResult = rateLimited.generateFollowupDraft(lead, List.of());

        assertFalse(httpErrResult.aiGenerated());
        assertTrue(httpErrResult.statusMessage().contains("429"));
        assertFalse(httpErrResult.whatsappDraft().isBlank());
    }

    @Test
    void analyzeBlockersShouldParseClustersAndHandleEmptyOrServerFailure() throws IOException {
        String geminiPayload = """
                {
                  "candidates": [
                    {
                      "content": {
                        "parts": [
                          {
                            "text": "{\\"clusters\\":[{\\"category\\":\\"Harga & Anggaran\\",\\"count\\":2,\\"percentage\\":\\"67%\\",\\"summary\\":\\"Klien meminta opsi cicilan termin atau paket bertahap.\\"},{\\"category\\":\\"Jadwal PIC\\",\\"count\\":1,\\"percentage\\":\\"33%\\",\\"summary\\":\\"PIC menunda survey lokasi hingga Januari.\\"}],\\"recommendations\\":[\\"Sediakan skema paket bertahap per gedung.\\",\\"Kirim estimasi ROI efisiensi jaringan sebelum meeting.\\",\\"Jadwalkan pengingat H-2 sebelum survey ulang.\\"]}"
                          }
                        ]
                      }
                    }
                  ]
                }
                """;
        String endpoint = startMockGeminiServer(200, geminiPayload, null);
        GeminiAiService service = new GeminiAiService("fake-test-key", endpoint, Duration.ofSeconds(5));

        List<Lead> leads = List.of(
                sampleLead("PT A", "Harga terlalu tinggi"),
                sampleLead("PT B", "Budget kuartal belum turun"),
                sampleLead("PT C", "PIC lagi dinas luar kota"),
                sampleLead("PT D", "Tidak Ada Kendala")
        );

        BlockerInsight insight = service.analyzeBlockers(leads, "Desember 2026");
        assertTrue(insight.aiGenerated());
        assertEquals(2, insight.clusters().size());
        assertEquals("Harga & Anggaran", insight.clusters().get(0).category());
        assertEquals(2, insight.clusters().get(0).count());
        assertEquals(3, insight.recommendations().size());

        // Kasus daftar kendala kosong
        BlockerInsight noBlockers = service.analyzeBlockers(List.of(sampleLead("PT Aman", "")), "Desember 2026");
        assertFalse(noBlockers.aiGenerated());
        assertTrue(noBlockers.clusters().isEmpty());

        // Kasus HTTP 500 -> graceful degradation
        tearDown();
        String endpoint500 = startMockGeminiServer(500, "{\"error\":\"internal\"}", null);
        GeminiAiService failingService = new GeminiAiService("fake-test-key", endpoint500, Duration.ofSeconds(5));
        BlockerInsight errInsight = failingService.analyzeBlockers(leads, "Desember 2026");
        assertFalse(errInsight.aiGenerated());
        assertTrue(errInsight.statusMessage().contains("500"));
    }
}
