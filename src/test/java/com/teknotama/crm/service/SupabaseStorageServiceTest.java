package com.teknotama.crm.service;

import com.sun.net.httpserver.HttpServer;
import com.teknotama.crm.service.SupabaseStorageService.DeleteResult;
import com.teknotama.crm.service.SupabaseStorageService.DownloadResult;
import com.teknotama.crm.service.SupabaseStorageService.SignedUrlResult;
import com.teknotama.crm.service.SupabaseStorageService.UploadResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Whitebox &amp; mock-HTTP integration test untuk {@link SupabaseStorageService}
 * (validasi {@code BR-07}, sanitasi path storage, upload, Signed URL, download pratinjau,
 * hapus objek anti-orphan, dan Graceful Degradation {@code NFR.TCRM.01-003}).
 */
class SupabaseStorageServiceTest {

    @TempDir
    Path tempDir;

    private HttpServer server;

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void validateImageFileShouldAcceptValidExtensionsAndRejectInvalidOrOversized() throws IOException {
        SupabaseStorageService service = new SupabaseStorageService("", "", "lead-docs", Duration.ofSeconds(2));

        Path validJpg = tempDir.resolve("survey_ciawi.JPG");
        Files.write(validJpg, new byte[]{1, 2, 3, 4});
        assertTrue(service.validateImageFile(validJpg).isEmpty());

        Path validPng = tempDir.resolve("rack_panel.png");
        Files.write(validPng, new byte[]{10, 20});
        assertTrue(service.validateImageFile(validPng).isEmpty());

        Path validWebp = tempDir.resolve("heatmap.webp");
        Files.write(validWebp, new byte[]{7, 8});
        assertTrue(service.validateImageFile(validWebp).isEmpty());

        Path invalidPdf = tempDir.resolve("penawaran.pdf");
        Files.write(invalidPdf, new byte[]{1, 2, 3});
        List<String> pdfErrors = service.validateImageFile(invalidPdf);
        assertFalse(pdfErrors.isEmpty());
        assertTrue(pdfErrors.get(0).contains("BR-07"));

        Path emptyImg = tempDir.resolve("kosong.jpg");
        Files.write(emptyImg, new byte[0]);
        assertFalse(service.validateImageFile(emptyImg).isEmpty());

        assertFalse(service.validateImageFile(tempDir.resolve("tidak_ada.jpg")).isEmpty());
        assertFalse(service.validateImageFile(null).isEmpty());

        // Buat berkas tepat 5.242.881 byte (1 byte di atas batas 5 MB)
        Path overLimit = tempDir.resolve("kebesaran.jpeg");
        try (SeekableByteChannel ch = Files.newByteChannel(
                overLimit, StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING
        )) {
            ch.position(SupabaseStorageService.MAX_FILE_SIZE_BYTES);
            ch.write(ByteBuffer.wrap(new byte[]{1}));
        }
        List<String> overErrors = service.validateImageFile(overLimit);
        assertFalse(overErrors.isEmpty());
        assertTrue(overErrors.get(0).contains("5 MB"));
    }

    @Test
    void buildStoragePathShouldSanitizeTraversalAndSpecialCharacters() {
        SupabaseStorageService service = new SupabaseStorageService("", "", "lead-docs", Duration.ofSeconds(2));
        String path = service.buildStoragePath(42L, "../../etc/passwd foto survey #1 (Ciawi).PNG");

        assertTrue(path.startsWith("leads/42/"));
        assertTrue(path.endsWith("_passwd_foto_survey_1_Ciawi.png") || path.endsWith("_foto_survey_1_Ciawi.png"));
        assertFalse(path.contains(".."));
        assertFalse(path.contains("\\"));
        assertFalse(path.contains(" "));
    }

    @Test
    void uploadImageShouldSendSupabaseHeadersAndFallbackGracefullyWhenUnconfigured() throws IOException {
        Path pngFile = tempDir.resolve("ap_lantai_2.png");
        byte[] imgBytes = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A};
        Files.write(pngFile, imgBytes);

        // Skenario 1: belum dikonfigurasi -> Graceful Degradation tanpa exception
        SupabaseStorageService unconfigured = new SupabaseStorageService(
                "https://YOUR_PROJECT_REF.supabase.co",
                "YOUR_SUPABASE_SERVICE_OR_ANON_KEY",
                "lead-docs",
                Duration.ofSeconds(2)
        );
        assertFalse(unconfigured.isConfigured());
        UploadResult unconfRes = unconfigured.uploadImage(15L, pngFile);
        assertFalse(unconfRes.success());
        assertTrue(unconfRes.message().contains("supabase.url"));

        // Skenario 2: HTTP mock 200 OK
        AtomicReference<String> capturedUri = new AtomicReference<>();
        AtomicReference<String> capturedApiKey = new AtomicReference<>();
        AtomicReference<String> capturedAuth = new AtomicReference<>();
        AtomicReference<String> capturedContentType = new AtomicReference<>();
        AtomicReference<String> capturedUpsert = new AtomicReference<>();
        AtomicReference<byte[]> capturedBody = new AtomicReference<>();

        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/storage/v1/object/lead-docs/", exchange -> {
            capturedUri.set(exchange.getRequestURI().toString());
            capturedApiKey.set(exchange.getRequestHeaders().getFirst("apikey"));
            capturedAuth.set(exchange.getRequestHeaders().getFirst("Authorization"));
            capturedContentType.set(exchange.getRequestHeaders().getFirst("Content-Type"));
            capturedUpsert.set(exchange.getRequestHeaders().getFirst("x-upsert"));
            capturedBody.set(exchange.getRequestBody().readAllBytes());

            byte[] okResp = "{\"Key\":\"lead-docs/demo\"}".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, okResp.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(okResp);
            }
        });
        server.start();

        String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
        SupabaseStorageService mockService = new SupabaseStorageService(
                baseUrl, "fake-supabase-key", "lead-docs", Duration.ofSeconds(5)
        );
        assertTrue(mockService.isConfigured());

        UploadResult ok = mockService.uploadImage(15L, pngFile);
        assertTrue(ok.success());
        assertEquals("lead-docs", ok.bucket());
        assertEquals("image/png", ok.mimeType());
        assertEquals(imgBytes.length, ok.sizeBytes());
        assertTrue(ok.storagePath().startsWith("leads/15/"));
        assertTrue(capturedUri.get().startsWith("/storage/v1/object/lead-docs/leads/15/"));
        assertEquals("fake-supabase-key", capturedApiKey.get());
        assertEquals("Bearer fake-supabase-key", capturedAuth.get());
        assertEquals("image/png", capturedContentType.get());
        assertEquals("false", capturedUpsert.get());
        assertArrayEquals(imgBytes, capturedBody.get());
    }

    @Test
    void signedUrlDownloadAndDeleteShouldParseJsonAndHandleHttpErrors() throws IOException {
        byte[] expectedBytes = new byte[]{11, 22, 33, 44, 55};
        AtomicReference<String> signReqBody = new AtomicReference<>();
        AtomicInteger deleteStatusMode = new AtomicInteger(200);

        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/storage/v1/object/sign/lead-docs/", exchange -> {
            signReqBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(200, expectedBytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(expectedBytes);
                }
                return;
            }
            byte[] resp = "{\"signedURL\":\"/object/sign/lead-docs/leads/7/demo.jpg?token=signed-abc\"}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, resp.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(resp);
            }
        });
        server.createContext("/storage/v1/object/lead-docs/", exchange -> {
            int code = deleteStatusMode.get();
            byte[] resp = (code == 200 ? "{\"message\":\"Deleted\"}" : "{\"error\":\"fail\"}").getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(code, resp.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(resp);
            }
        });
        server.start();

        String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
        SupabaseStorageService service = new SupabaseStorageService(
                baseUrl, "fake-supabase-key", "lead-docs", Duration.ofSeconds(5)
        );

        SignedUrlResult signed = service.createSignedUrl("leads/7/demo.jpg", 300);
        assertTrue(signed.success());
        assertTrue(signReqBody.get().contains("\"expiresIn\":300"));
        assertEquals(baseUrl + "/storage/v1/object/sign/lead-docs/leads/7/demo.jpg?token=signed-abc", signed.signedUrl());

        DownloadResult dl = service.downloadBytesFromUrl(signed.signedUrl());
        assertTrue(dl.success());
        assertArrayEquals(expectedBytes, dl.data());

        // Uji DELETE 200, 404 (idempoten dianggap bersih), dan 500 (gagal ramah)
        DeleteResult del200 = service.deleteObject("leads/7/demo.jpg");
        assertTrue(del200.success());

        deleteStatusMode.set(404);
        DeleteResult del404 = service.deleteObject("leads/7/demo.jpg");
        assertTrue(del404.success());

        deleteStatusMode.set(500);
        DeleteResult del500 = service.deleteObject("leads/7/demo.jpg");
        assertFalse(del500.success());
        assertTrue(del500.message().contains("500"));
    }
}
