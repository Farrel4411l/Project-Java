package com.teknotama.crm.service;

import com.teknotama.crm.model.Lead;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * <h2>Layanan Ekspor Daftar Prospek ke CSV (UTF-8 BOM, Standar RFC 4180)</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 2 — File Export Service ({@code com.teknotama.crm.service}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-010} (ekspor internal rapi di Microsoft Excel, ref: {@code INT.01-009}).</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-025} (17 kolom termasuk pemilik &amp; pengubah terakhir, awalan UTF-8 BOM + RFC 4180 + anti Formula Injection), {@code UC-09}.</li>
 *     <li><b>Traceability SDD:</b> Section 5.2.2.2 ({@code CsvExporter}), Section 6.3 (External Data), Section 8.4 (File System Interface).</li>
 *     <li><b>Sintaks &amp; Konsep Java Kunci:</b>
 *         <ul>
 *             <li>Menulis tepat 3 byte UTF-8 BOM ({@code 0xEF, 0xBB, 0xBF}) ke {@link OutputStream} sebelum teks CSV
 *                 agar Microsoft Excel (Windows/macOS) langsung mendeteksi encoding UTF-8 dan memisahkan kolom otomatis.</li>
 *             <li>Escaping RFC 4180 + sanitasi <i>CSV Formula Injection</i> di {@link #escapeCsv(String)}: menetralkan awal
 *                 {@code =}, {@code +}, {@code -}, {@code @}, {@code \t} dengan awalan {@code '} sehingga rumus maupun
 *                 nomor WhatsApp {@code +62...} aman tidak diubah Excel menjadi notasi ilmiah, lalu membungkus tanda kutip
 *                 ganda bila berisi koma, kutip ganda, atau baris baru.</li>
 *             <li>Pemisah baris standar CSV {@code "\r\n"} (CRLF).</li>
 *         </ul>
 *     </li>
 * </ul>
 */
public class CsvExporter {

    // Penanda byte UTF-8 Byte Order Mark (BOM) yang dikenali Microsoft Excel agar karakter & kolom terbaca sempurna.
    private static final byte[] UTF8_BOM = new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};

    private static final String[] HEADERS = {
            "ID",
            "Perusahaan",
            "Nama PIC",
            "Email",
            "No. WhatsApp",
            "Lokasi Proyek",
            "Kategori Layanan",
            "Status Pipeline",
            "Jadwal Follow-Up",
            "Kendala Kunjungan / Closing",
            "Status Dokumentasi Penagihan",
            "Ringkasan BOQ",
            "Riwayat Komunikasi & Catatan Sales",
            "PIC Sales (Pemilik)",
            "Diperbarui Oleh",
            "Dibuat Pada",
            "Diperbarui Pada"
    };

    /**
     * Menulis daftar prospek ke berkas target dalam format CSV UTF-8 dengan BOM (SDD 5.2.2.2 &amp; 8.3).
     *
     * @param leads      daftar prospek yang akan diekspor
     * @param targetFile jalur file tujuan
     * @throws IOException bila gagal menulis ke disk atau file sedang dikunci Microsoft Excel
     */
    public void exportToCsv(List<Lead> leads, Path targetFile) throws IOException {
        Path parent = targetFile.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        // Tulis BOM biner ke OutputStream terlebih dahulu, baru tulis teks CSV UTF-8 lewat OutputStreamWriter.
        try (OutputStream os = Files.newOutputStream(targetFile);
             Writer writer = new OutputStreamWriter(os, StandardCharsets.UTF_8)) {
            os.write(UTF8_BOM);
            writer.write(toCsvContent(leads));
        }
    }

    /**
     * Alias kompatibilitas untuk {@link #exportToCsv(List, Path)}.
     */
    public void export(List<Lead> leads, Path targetFile) throws IOException {
        exportToCsv(leads, targetFile);
    }

    /**
     * Menghasilkan isi string CSV lengkap (header 17 kolom + seluruh baris data) sesuai standar RFC 4180.
     */
    public String toCsvContent(List<Lead> leads) {
        StringBuilder sb = new StringBuilder();
        appendRow(sb, HEADERS);

        if (leads != null) {
            for (Lead lead : leads) {
                appendRow(sb, new String[]{
                        String.valueOf(lead.getId()),
                        nullToEmpty(lead.getCompanyName()),
                        nullToEmpty(lead.getPicName()),
                        nullToEmpty(lead.getEmail()),
                        nullToEmpty(lead.getWhatsapp()),
                        nullToEmpty(lead.getLocation()),
                        lead.getServiceCategory() != null ? lead.getServiceCategory().getLabel() : "",
                        lead.getStatus() != null ? lead.getStatus().getLabel() : "",
                        nullToEmpty(lead.getFollowupDate()),
                        nullToEmpty(lead.getBlockerReason()),
                        lead.getDocStatus() != null ? lead.getDocStatus().getLabel() : "",
                        nullToEmpty(lead.getBoqSummary()),
                        nullToEmpty(lead.getSalesNotes()),
                        nullToEmpty(lead.getAssignedToName()),
                        nullToEmpty(lead.getUpdatedByName()),
                        nullToEmpty(lead.getCreatedAt()),
                        nullToEmpty(lead.getUpdatedAt())
                });
            }
        }
        return sb.toString();
    }

    /**
     * Melakukan sanitasi <i>CSV Formula Injection</i> (netralisasi karakter awal {@code =}, {@code +}, {@code -}, {@code @}, {@code \t})
     * serta escaping field CSV sesuai RFC 4180 (membungkus tanda kutip jika mengandung koma,
     * tanda kutip ganda, atau karakter baris baru, serta menggandakan {@code "} menjadi {@code ""}).
     */
    public static String escapeCsv(String raw) {
        if (raw == null) {
            return "";
        }
        // Langkah 1: Cegah eksekusi rumus berbahaya di Excel (=, +, -, @, Tab) & lindungi nomor +62...
        String sanitized = sanitizeFormulaInjection(raw);
        // Langkah 2 (RFC 4180): Jika teks mengandung koma, kutip ganda, atau baris baru, bungkus dengan "..."
        // dan gandakan tanda kutip internal (" menjadi "") agar kolom Excel tidak bergeser/pecah.
        boolean needsQuote = sanitized.indexOf(',') >= 0
                || sanitized.indexOf('"') >= 0
                || sanitized.indexOf('\n') >= 0
                || sanitized.indexOf('\r') >= 0;
        if (!needsQuote) {
            return sanitized;
        }
        return "\"" + sanitized.replace("\"", "\"\"") + "\"";
    }

    private static String sanitizeFormulaInjection(String value) {
        if (value.isEmpty()) {
            return value;
        }
        // Menambahkan apostrof (') di depan karakter pemicu formula memaksa Excel memperlakukannya sebagai teks murni.
        char first = value.charAt(0);
        if (first == '=' || first == '+' || first == '-' || first == '@' || first == '\t') {
            return "'" + value;
        }
        return value;
    }

    private void appendRow(StringBuilder sb, String[] columns) {
        for (int i = 0; i < columns.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escapeCsv(columns[i]));
        }
        sb.append("\r\n");
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
