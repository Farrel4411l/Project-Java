package com.teknotama.crm.service;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.teknotama.crm.config.ConfigLoader;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * <h2>Layanan Two-Tier Object Storage — Supabase Storage REST API (Storage #1)</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 2 — Cloud Object Storage Service ({@code com.teknotama.crm.service}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-006}, {@code NFR.TCRM.01-001} (private bucket + Signed URL), {@code NFR.TCRM.01-003} (Graceful Degradation).</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-016} ({@code UC-05}), {@code SRS.TCRM.01-010} ({@code UC-04}), Aturan Bisnis {@code BR-07} (maks. 5 MB, 0 {@code BYTEA}).</li>
 *     <li><b>Traceability SDD:</b> Section 3 (Two-Tier Storage), Section 5.2.2, Section 6.1.1–6.1.2 (Anti-Orphan File), Section 8.2 (Supabase Storage REST).</li>
 *     <li><b>Sintaks &amp; Konsep Java Kunci:</b>
 *         <ul>
 *             <li>{@link HttpClient} bawaan Java 17 (timeout 30 detik) untuk panggilan {@code POST}, {@code GET}, dan {@code DELETE} ke Supabase Storage REST API port 443.</li>
 *             <li>4 tipe kembalian immutable {@code public record} ({@link UploadResult}, {@link SignedUrlResult}, {@link DownloadResult}, {@link DeleteResult}).</li>
 *             <li>Sanitasi nama berkas &amp; pencegahan <i>path traversal</i> melalui {@link #buildStoragePath(long, String)}.</li>
 *             <li>Parsing JSON respons {@code signedURL} memakai {@link JsonParser} (Gson) tanpa uncaught exception saat jaringan/konfigurasi tidak aktif.</li>
 *         </ul>
 *     </li>
 * </ul>
 */
public class SupabaseStorageService {

    public static final long MAX_FILE_SIZE_BYTES = 5L * 1024L * 1024L;
    public static final int DEFAULT_SIGNED_URL_EXPIRES_SECONDS = 300;
    private static final long MAX_DOWNLOAD_SIZE_BYTES = 10L * 1024L * 1024L;
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(30);
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".webp");

    private final String supabaseUrl;
    private final String supabaseKey;
    private final String bucket;
    private final Duration timeout;
    private final HttpClient httpClient;

    /** Konstruktor produksi yang mengambil konfigurasi bucket &amp; kredensial dari {@link ConfigLoader}. */
    public SupabaseStorageService(ConfigLoader configLoader) {
        this(
                configLoader != null ? configLoader.getSupabaseUrl().orElse("") : "",
                configLoader != null ? configLoader.getSupabaseKey().orElse("") : "",
                configLoader != null ? configLoader.getSupabaseStorageBucket() : ConfigLoader.DEFAULT_SUPABASE_STORAGE_BUCKET,
                DEFAULT_TIMEOUT
        );
    }

    /** Konstruktor dengan parameter injektable untuk pengujian JUnit offline memakai HTTP mock server. */
    public SupabaseStorageService(String supabaseUrl, String supabaseKey, String bucket, Duration timeout) {
        this.supabaseUrl = stripTrailingSlash(supabaseUrl);
        this.supabaseKey = supabaseKey == null ? "" : supabaseKey.trim();
        String trimmedBucket = bucket == null ? "" : bucket.trim();
        this.bucket = trimmedBucket.isEmpty() ? ConfigLoader.DEFAULT_SUPABASE_STORAGE_BUCKET : trimmedBucket;
        this.timeout = timeout != null ? timeout : DEFAULT_TIMEOUT;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(this.timeout)
                .build();
    }

    public String getBucket() {
        return bucket;
    }

    /** Mengembalikan {@code true} bila URL dan key Supabase Storage telah diisi nyata (bukan placeholder). */
    public boolean isConfigured() {
        return !supabaseUrl.isEmpty()
                && !supabaseUrl.contains("YOUR_")
                && !supabaseKey.isEmpty()
                && !supabaseKey.contains("YOUR_")
                && !bucket.isEmpty();
    }

    /**
     * Memvalidasi berkas foto lokal sesuai {@code BR-07}: eksistensi berkas reguler,
     * ekstensi hanya {@code .jpg}, {@code .jpeg}, {@code .png}, atau {@code .webp} (case-insensitive),
     * serta ukuran lebih dari 0 dan maksimal 5 MB (5.242.880 byte).
     */
    public List<String> validateImageFile(Path file) {
        List<String> errors = new ArrayList<>();
        if (file == null) {
            errors.add("Berkas foto tidak boleh kosong.");
            return errors;
        }
        if (!Files.exists(file) || !Files.isRegularFile(file)) {
            errors.add("Berkas foto tidak ditemukan atau bukan berkas reguler: " + file.getFileName());
            return errors;
        }

        String fileName = file.getFileName() != null ? file.getFileName().toString() : "";
        String mimeType = detectMimeType(fileName);
        if (mimeType.isEmpty()) {
            errors.add("Format berkas tidak didukung (BR-07). Hanya foto .jpg, .jpeg, .png, atau .webp yang diizinkan.");
        }

        try {
            long size = Files.size(file);
            if (size <= 0) {
                errors.add("Berkas foto kosong (0 byte) dan tidak dapat diunggah.");
            } else if (size > MAX_FILE_SIZE_BYTES) {
                errors.add("Ukuran berkas melebihi batas maksimal 5 MB / 5.242.880 byte (BR-07).");
            }
        } catch (IOException ex) {
            errors.add("Gagal membaca ukuran berkas foto: " + ex.getMessage());
        }
        return errors;
    }

    /** Mendeteksi tipe MIME gambar yang diizinkan berdasarkan ekstensi berkas. */
    public String detectMimeType(String fileName) {
        if (fileName == null) {
            return "";
        }
        String lower = fileName.trim().toLowerCase(Locale.ROOT);
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        if (lower.endsWith(".png")) {
            return "image/png";
        }
        if (lower.endsWith(".webp")) {
            return "image/webp";
        }
        return "";
    }

    /**
     * Menghasilkan {@code storage_path} unik bebas <i>path traversal</i> berpola
     * {@code leads/{leadId}/{uuid}_{sanitizedFileName}}.
     */
    public String buildStoragePath(long leadId, String originalFileName) {
        String raw = originalFileName == null ? "" : originalFileName.trim();
        // Keamanan Path Traversal: buang seluruh segmen direktori ('/' atau '\') dan pola '..' agar penyerang
        // tidak bisa menulis keluar dari folder bucket 'leads/{leadId}/' (misal '../../etc/passwd').
        int slashIdx = Math.max(raw.lastIndexOf('/'), raw.lastIndexOf('\\'));
        String baseName = slashIdx >= 0 ? raw.substring(slashIdx + 1) : raw;
        baseName = baseName.replace("..", "");

        int dotIdx = baseName.lastIndexOf('.');
        String stem = dotIdx > 0 ? baseName.substring(0, dotIdx) : baseName;
        String ext = dotIdx > 0 ? baseName.substring(dotIdx).toLowerCase(Locale.ROOT) : "";

        // Whitelist ekstensi ketat sesuai BR-07 (.jpg, .jpeg, .png, .webp).
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            ext = ".jpg";
        }

        // Ganti spasi & simbol khusus menjadi underscore '_' agar URL REST & Signed URL selalu aman tanpa karakter ilegal.
        String sanitizedStem = stem.replaceAll("[^a-zA-Z0-9_-]+", "_")
                .replaceAll("_+", "_")
                .replaceAll("^_+|_+$", "");
        if (sanitizedStem.isEmpty()) {
            sanitizedStem = "foto_bukti";
        }
        if (sanitizedStem.length() > 64) {
            sanitizedStem = sanitizedStem.substring(0, 64);
        }

        // Sisipkan UUID v4 acak 128-bit agar dua foto bernama sama ('foto.jpg') tidak pernah saling menimpa di bucket.
        String safeFileName = sanitizedStem + ext;
        return "leads/" + leadId + "/" + UUID.randomUUID() + "_" + safeFileName;
    }

    /**
     * Mengunggah biner gambar tervalidasi ke private bucket Supabase Storage ({@code POST /storage/v1/object/{bucket}/{path}}).
     * Bila konfigurasi belum diisi atau terjadi kendala jaringan, mengembalikan {@link UploadResult} gagal
     * dengan pesan ramah Bahasa Indonesia tanpa melempar uncaught exception ({@code NFR.TCRM.01-003}).
     */
    public UploadResult uploadImage(long leadId, Path localFile) {
        List<String> errors = validateImageFile(localFile);
        if (!errors.isEmpty()) {
            return new UploadResult(false, bucket, "", "", 0L, String.join("\n", errors));
        }

        String fileName = localFile.getFileName().toString();
        String mimeType = detectMimeType(fileName);
        if (!isConfigured()) {
            return new UploadResult(
                    false,
                    bucket,
                    "",
                    mimeType,
                    0L,
                    "Supabase Storage belum dikonfigurasi (isi supabase.url & supabase.key pada config.properties)."
            );
        }

        byte[] fileBytes;
        try {
            fileBytes = Files.readAllBytes(localFile);
        } catch (IOException ex) {
            return new UploadResult(false, bucket, "", mimeType, 0L, "Gagal membaca berkas lokal: " + simplifyError(ex));
        }

        if (fileBytes.length == 0 || fileBytes.length > MAX_FILE_SIZE_BYTES) {
            return new UploadResult(
                    false,
                    bucket,
                    "",
                    mimeType,
                    fileBytes.length,
                    "Ukuran berkas foto harus antara 1 byte hingga 5 MB (5.242.880 byte)."
            );
        }

        String storagePath = buildStoragePath(leadId, fileName);
        String endpoint = supabaseUrl + "/storage/v1/object/"
                + encodeSingleSegment(bucket) + "/" + encodePathSegments(storagePath);

        try {
            // Kirim biner foto langsung ke endpoint REST Supabase Storage via Java 17 HttpClient (HTTPS port 443).
            // Header 'x-upsert: false' mencegah penimpaan berkas lama secara tidak sengaja.
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .timeout(timeout)
                    .header("apikey", supabaseKey)
                    .header("Authorization", "Bearer " + supabaseKey)
                    .header("Content-Type", mimeType)
                    .header("x-upsert", "false")
                    .POST(HttpRequest.BodyPublishers.ofByteArray(fileBytes))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return new UploadResult(
                        true,
                        bucket,
                        storagePath,
                        mimeType,
                        fileBytes.length,
                        "Foto bukti berhasil diunggah ke Supabase Storage."
                );
            }
            return new UploadResult(
                    false,
                    bucket,
                    "",
                    mimeType,
                    fileBytes.length,
                    "Supabase Storage menolak unggahan (HTTP " + response.statusCode() + "). Periksa bucket '"
                            + bucket + "', kebijakan akses, dan kunci supabase.key."
            );
        } catch (HttpTimeoutException ex) {
            return new UploadResult(
                    false,
                    bucket,
                    "",
                    mimeType,
                    fileBytes.length,
                    "Unggah foto ke Supabase Storage melewati batas waktu 30 detik (NFR.TCRM.01-003)."
            );
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return new UploadResult(false, bucket, "", mimeType, fileBytes.length, "Proses unggah foto dibatalkan.");
        } catch (Exception ex) {
            return new UploadResult(
                    false,
                    bucket,
                    "",
                    mimeType,
                    fileBytes.length,
                    "Gagal menghubungi Supabase Storage: " + simplifyError(ex)
            );
        }
    }

    /**
     * Membuat Signed URL akses sementara ({@code POST /storage/v1/object/sign/{bucket}/{path}})
     * untuk pratinjau gambar dari private bucket.
     */
    public SignedUrlResult createSignedUrl(String storagePath, int expiresInSeconds) {
        if (storagePath == null || storagePath.isBlank()) {
            return new SignedUrlResult(false, "", "Path objek storage tidak boleh kosong.");
        }
        if (!isConfigured()) {
            return new SignedUrlResult(
                    false,
                    "",
                    "Supabase Storage belum dikonfigurasi pada config.properties sehingga Signed URL tidak dapat dibuat."
            );
        }

        // Bucket 'lead-docs' bersifat PRIVATE (tidak bisa dibuka publik). Untuk melihat foto, aplikasi meminta
        // token Signed URL sementara yang otomatis kedaluwarsa setelah 300 detik (5 menit) sesuai NFR.TCRM.01-001.
        int effectiveExpires = expiresInSeconds > 0 ? expiresInSeconds : DEFAULT_SIGNED_URL_EXPIRES_SECONDS;
        String endpoint = supabaseUrl + "/storage/v1/object/sign/"
                + encodeSingleSegment(bucket) + "/" + encodePathSegments(storagePath.trim());
        JsonObject body = new JsonObject();
        body.addProperty("expiresIn", effectiveExpires);

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .timeout(timeout)
                    .header("apikey", supabaseKey)
                    .header("Authorization", "Bearer " + supabaseKey)
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return new SignedUrlResult(
                        false,
                        "",
                        "Gagal membuat Signed URL pratinjau (HTTP " + response.statusCode() + ")."
                );
            }

            String fullSignedUrl = resolveSignedUrlFromJson(response.body());
            if (fullSignedUrl.isEmpty()) {
                return new SignedUrlResult(false, "", "Respons Signed URL dari Supabase Storage tidak valid.");
            }
            return new SignedUrlResult(true, fullSignedUrl, "Signed URL berhasil dibuat.");
        } catch (HttpTimeoutException ex) {
            return new SignedUrlResult(false, "", "Permintaan Signed URL ke Supabase Storage timeout (30 detik).");
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return new SignedUrlResult(false, "", "Pembuatan Signed URL dibatalkan.");
        } catch (Exception ex) {
            return new SignedUrlResult(false, "", "Gagal membuat Signed URL pratinjau: " + simplifyError(ex));
        }
    }

    /** Mem-parsing bidang {@code signedURL} / {@code signedUrl} dari JSON Supabase dan membentuk URL absolut utuh. */
    String resolveSignedUrlFromJson(String jsonBody) {
        if (jsonBody == null || jsonBody.isBlank()) {
            return "";
        }
        JsonElement parsed = JsonParser.parseString(jsonBody);
        if (!parsed.isJsonObject()) {
            return "";
        }
        JsonObject obj = parsed.getAsJsonObject();
        String raw = "";
        if (obj.has("signedURL") && obj.get("signedURL").isJsonPrimitive()) {
            raw = obj.get("signedURL").getAsString().trim();
        } else if (obj.has("signedUrl") && obj.get("signedUrl").isJsonPrimitive()) {
            raw = obj.get("signedUrl").getAsString().trim();
        }
        if (raw.isEmpty()) {
            return "";
        }
        if (raw.startsWith("http://") || raw.startsWith("https://")) {
            return raw;
        }
        if (raw.startsWith("/storage/v1/")) {
            return supabaseUrl + raw;
        }
        if (raw.startsWith("/")) {
            return supabaseUrl + "/storage/v1" + raw;
        }
        return supabaseUrl + "/storage/v1/" + raw;
    }

    /**
     * Mengunduh biner gambar dari Signed URL untuk ditampilkan sebagai pratinjau {@code ImageIcon} di Swing.
     */
    public DownloadResult downloadBytesFromUrl(String signedUrl) {
        if (signedUrl == null || signedUrl.isBlank()) {
            return new DownloadResult(false, new byte[0], "URL pratinjau gambar kosong.");
        }
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(signedUrl.trim()))
                    .timeout(timeout)
                    .GET()
                    .build();

            HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return new DownloadResult(
                        false,
                        new byte[0],
                        "Gagal mengunduh pratinjau gambar dari Supabase Storage (HTTP " + response.statusCode() + ")."
                );
            }
            byte[] data = response.body();
            if (data == null || data.length == 0) {
                return new DownloadResult(false, new byte[0], "Berkas gambar yang diunduh kosong.");
            }
            if (data.length > MAX_DOWNLOAD_SIZE_BYTES) {
                return new DownloadResult(false, new byte[0], "Ukuran unduhan gambar melebihi batas pratinjau aman 10 MB.");
            }
            return new DownloadResult(true, data, "Pratinjau gambar berhasil dimuat.");
        } catch (HttpTimeoutException ex) {
            return new DownloadResult(false, new byte[0], "Pengunduhan pratinjau foto timeout (30 detik).");
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return new DownloadResult(false, new byte[0], "Pengunduhan pratinjau foto dibatalkan.");
        } catch (Exception ex) {
            return new DownloadResult(false, new byte[0], "Gagal mengunduh gambar pratinjau: " + simplifyError(ex));
        }
    }

    /**
     * Menghapus objek fisik pada bucket Supabase Storage ({@code DELETE /storage/v1/object/{bucket}/{path}})
     * untuk mencegah penumpukan <i>orphan file</i> (SDD Section 6.1.2).
     */
    public DeleteResult deleteObject(String storagePath) {
        if (storagePath == null || storagePath.isBlank()) {
            return new DeleteResult(false, "Path objek storage kosong.");
        }
        if (!isConfigured()) {
            return new DeleteResult(
                    false,
                    "Supabase Storage belum dikonfigurasi pada config.properties sehingga objek bucket tidak dapat dihapus."
            );
        }

        String endpoint = supabaseUrl + "/storage/v1/object/"
                + encodeSingleSegment(bucket) + "/" + encodePathSegments(storagePath.trim());
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .timeout(timeout)
                    .header("apikey", supabaseKey)
                    .header("Authorization", "Bearer " + supabaseKey)
                    .DELETE()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return new DeleteResult(true, "Objek foto berhasil dihapus dari Supabase Storage.");
            }
            // Idempotensi HTTP 404: jika objek memang sudah tiada di bucket, anggap bersih agar metadata DB aman dihapus.
            if (response.statusCode() == 404) {
                return new DeleteResult(true, "Objek sudah tidak ditemukan di bucket (dianggap bersih).");
            }
            return new DeleteResult(
                    false,
                    "Gagal menghapus objek di Supabase Storage (HTTP " + response.statusCode() + ")."
            );
        } catch (HttpTimeoutException ex) {
            return new DeleteResult(false, "Penghapusan objek di Supabase Storage timeout (30 detik).");
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return new DeleteResult(false, "Penghapusan objek storage dibatalkan.");
        } catch (Exception ex) {
            return new DeleteResult(false, "Gagal menghubungi Supabase Storage saat hapus objek: " + simplifyError(ex));
        }
    }

    private static String encodePathSegments(String path) {
        String normalized = path.replace('\\', '/');
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        String[] parts = normalized.split("/");
        List<String> encoded = new ArrayList<>(parts.length);
        for (String part : parts) {
            if (!part.isEmpty()) {
                encoded.add(encodeSingleSegment(part));
            }
        }
        return String.join("/", encoded);
    }

    private static String encodeSingleSegment(String segment) {
        return URLEncoder.encode(segment, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private static String stripTrailingSlash(String url) {
        String result = url == null ? "" : url.trim();
        while (result.endsWith("/")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }

    private static String simplifyError(Exception ex) {
        String msg = ex.getMessage();
        if (msg == null || msg.isBlank()) {
            return ex.getClass().getSimpleName();
        }
        String clean = msg.replace('\n', ' ').trim();
        return clean.length() > 120 ? clean.substring(0, 120) + "..." : clean;
    }

    /** Hasil unggah objek foto ke Supabase Storage ({@code BR-07}). */
    public record UploadResult(
            boolean success,
            String bucket,
            String storagePath,
            String mimeType,
            long sizeBytes,
            String message
    ) {
    }

    /** Hasil pembuatan Signed URL sementara untuk akses private bucket. */
    public record SignedUrlResult(
            boolean success,
            String signedUrl,
            String message
    ) {
    }

    /** Hasil pengunduhan byte gambar untuk pratinjau Swing. */
    public record DownloadResult(
            boolean success,
            byte[] data,
            String message
    ) {
        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof DownloadResult other)) {
                return false;
            }
            return success == other.success
                    && Arrays.equals(data, other.data)
                    && java.util.Objects.equals(message, other.message);
        }

        @Override
        public int hashCode() {
            int result = Boolean.hashCode(success);
            result = 31 * result + Arrays.hashCode(data);
            result = 31 * result + java.util.Objects.hashCode(message);
            return result;
        }
    }

    /** Hasil penghapusan objek fisik di bucket Supabase Storage. */
    public record DeleteResult(
            boolean success,
            String message
    ) {
    }
}
