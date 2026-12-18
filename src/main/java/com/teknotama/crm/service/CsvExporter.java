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
 * Mengekspor daftar prospek B2B ke berkas CSV ber-UTF-8 BOM (17 kolom termasuk PIC Sales &amp; Pengubah Terakhir)
 * agar dapat langsung dibuka rapi di Microsoft Excel (Windows, Linux, &amp; macOS) tanpa karakter rusak.
 */
public class CsvExporter {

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
     * Menulis daftar prospek ke berkas target dalam format CSV UTF-8 dengan BOM (SDD 5.2.2.2.1).
     *
     * @param leads      daftar prospek yang akan diekspor
     * @param targetFile jalur file tujuan
     * @throws IOException bila gagal menulis ke disk atau file sedang dikunci
     */
    public void exportToCsv(List<Lead> leads, Path targetFile) throws IOException {
        Path parent = targetFile.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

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
     * Menghasilkan isi string CSV lengkap (header 15 kolom + seluruh baris) sesuai standar RFC 4180.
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
     * Melakukan escaping field CSV sesuai RFC 4180 (koma, tanda kutip ganda, dan baris baru).
     */
    public static String escapeCsv(String raw) {
        if (raw == null) {
            return "";
        }
        boolean needsQuote = raw.indexOf(',') >= 0
                || raw.indexOf('"') >= 0
                || raw.indexOf('\n') >= 0
                || raw.indexOf('\r') >= 0;
        if (!needsQuote) {
            return raw;
        }
        return "\"" + raw.replace("\"", "\"\"") + "\"";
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
