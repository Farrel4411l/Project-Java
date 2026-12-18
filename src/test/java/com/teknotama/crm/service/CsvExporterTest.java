package com.teknotama.crm.service;

import com.teknotama.crm.model.DocBillingStatus;
import com.teknotama.crm.model.Lead;
import com.teknotama.crm.model.LeadStatus;
import com.teknotama.crm.model.ServiceCategory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Whitebox unit test untuk {@link CsvExporter} (UTF-8 BOM 3 byte, 17 kolom multi-user, dan RFC 4180 escaping).
 */
class CsvExporterTest {

    @TempDir
    Path tempDir;

    @Test
    void exportShouldWriteUtf8Bom17ColumnsAndEscapeCommasQuotesNewlines() throws IOException {
        Lead lead = new Lead();
        lead.setId(7L);
        lead.setCompanyName("PT Teknologi Maju, Tbk");
        lead.setPicName("Rina \"Riri\" Kartika");
        lead.setEmail("rina@majutek.co.id");
        lead.setWhatsapp("081299887766");
        lead.setLocation("Kawasan Industri Jababeka, Bekasi");
        lead.setServiceCategory(ServiceCategory.ENTERPRISE_WIFI);
        lead.setStatus(LeadStatus.QUOTATION);
        lead.setFollowupDate("2026-12-08");
        lead.setBlockerReason("Harga Penawaran Belum Cocok, perlu negosiasi");
        lead.setDocStatus(DocBillingStatus.MENUNGGU_DOK);
        lead.setBoqSummary("12x AP WiFi 6E, 2x PoE Switch \"Core\"");
        lead.setSalesNotes("Baris satu\nBaris dua");
        lead.setAssignedToName("Pak Bram Bravo");
        lead.setUpdatedByName("Tim Marketing B");
        lead.setCreatedAt("2026-11-29 10:00:00");
        lead.setUpdatedAt("2026-11-29 11:00:00");

        Path csvFile = tempDir.resolve("exports").resolve("prospek.csv");
        CsvExporter exporter = new CsvExporter();
        exporter.exportToCsv(List.of(lead), csvFile);

        byte[] bytes = Files.readAllBytes(csvFile);
        assertTrue(bytes.length > 3);
        assertEquals((byte) 0xEF, bytes[0]);
        assertEquals((byte) 0xBB, bytes[1]);
        assertEquals((byte) 0xBF, bytes[2]);

        String contentWithoutBom = new String(bytes, 3, bytes.length - 3, StandardCharsets.UTF_8);
        String headerLine = contentWithoutBom.split("\r\n")[0];
        assertEquals(17, headerLine.split(",").length);
        assertTrue(headerLine.contains("Kendala Kunjungan / Closing"));
        assertTrue(headerLine.contains("Status Dokumentasi Penagihan"));
        assertTrue(headerLine.contains("PIC Sales (Pemilik)"));
        assertTrue(headerLine.contains("Diperbarui Oleh"));

        assertTrue(contentWithoutBom.contains("\"PT Teknologi Maju, Tbk\""));
        assertTrue(contentWithoutBom.contains("\"Rina \"\"Riri\"\" Kartika\""));
        assertTrue(contentWithoutBom.contains("\"Harga Penawaran Belum Cocok, perlu negosiasi\""));
        assertTrue(contentWithoutBom.contains("Menunggu Dokumentasi"));
        assertTrue(contentWithoutBom.contains("\"12x AP WiFi 6E, 2x PoE Switch \"\"Core\"\"\""));
        assertTrue(contentWithoutBom.contains("\"Baris satu\nBaris dua\""));
        assertTrue(contentWithoutBom.contains("Pak Bram Bravo"));
        assertTrue(contentWithoutBom.contains("Tim Marketing B"));
    }

    @Test
    void exportEmptyListShouldStillWriteHeaderWithBom() throws IOException {
        Path csvFile = tempDir.resolve("empty.csv");
        new CsvExporter().exportToCsv(List.of(), csvFile);

        byte[] bytes = Files.readAllBytes(csvFile);
        assertEquals((byte) 0xEF, bytes[0]);
        assertEquals((byte) 0xBB, bytes[1]);
        assertEquals((byte) 0xBF, bytes[2]);

        String text = new String(bytes, 3, bytes.length - 3, StandardCharsets.UTF_8);
        assertTrue(text.contains("PIC Sales (Pemilik),Diperbarui Oleh,Dibuat Pada,Diperbarui Pada"));
    }

    @Test
    void escapeCsvShouldHandleNullAndPlainStrings() {
        assertEquals("", CsvExporter.escapeCsv(null));
        assertEquals("Jakarta Pusat", CsvExporter.escapeCsv("Jakarta Pusat"));
        assertEquals("\"A, B\"", CsvExporter.escapeCsv("A, B"));
        assertEquals("\"Say \"\"Hi\"\"\"", CsvExporter.escapeCsv("Say \"Hi\""));
    }

    @Test
    void escapeCsvShouldNeutralizeSpreadsheetFormulaInjectionAndPlusPhoneNumbers() {
        assertEquals("'=CMD|' /C calc'!A0", CsvExporter.escapeCsv("=CMD|' /C calc'!A0"));
        assertEquals("'+6281234567890", CsvExporter.escapeCsv("+6281234567890"));
        assertEquals("'-1+1", CsvExporter.escapeCsv("-1+1"));
        assertEquals("'@SUM(A1:A2)", CsvExporter.escapeCsv("@SUM(A1:A2)"));
        assertEquals("'\tTAB", CsvExporter.escapeCsv("\tTAB"));
        assertEquals("\"'=SUM(A1,B1)\"", CsvExporter.escapeCsv("=SUM(A1,B1)"));
    }
}
