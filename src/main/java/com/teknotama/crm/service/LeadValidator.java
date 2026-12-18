package com.teknotama.crm.service;

import com.teknotama.crm.model.Lead;
import com.teknotama.crm.model.LeadStatus;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * <h2>Validator Aturan Bisnis Prospek B2B ({@code BR-01} s.d. {@code BR-04})</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 2 — Domain Validation Service ({@code com.teknotama.crm.service}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-002} (validasi input ketat), {@code UR.TCRM.01-003} (aturan tanggal follow-up), {@code NFR.TCRM.01-004} (testable tanpa UI).</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-006}, {@code SRS.TCRM.01-007}, {@code SRS.TCRM.01-008}, {@code SRS.TCRM.01-012}, {@code UC-02}, {@code UC-03}.</li>
 *     <li><b>Traceability SDD:</b> Section 5.2.2.1 ({@code LeadValidator}).</li>
 *     <li><b>Sintaks &amp; Konsep Java Kunci:</b>
 *         <ul>
 *             <li>Regex terkompilasi sekali ({@code private static final Pattern}) agar hemat CPU saat validasi berulang.</li>
 *             <li>{@link DateTimeFormatter} dengan pola {@code "uuuu-MM-dd"} dan {@link ResolverStyle#STRICT}:
 *                 pola {@code uuuu} (bukan {@code yyyy}) wajib dipakai bersama {@code STRICT} di Java {@code java.time}
 *                 agar tanggal kalender mustahil seperti {@code 2026-02-30} otomatis ditolak dengan {@link DateTimeParseException}.</li>
 *             <li>Pemisahan murni dari Swing ({@code LeadFormDialog}) memungkinkan JUnit 5 menguji seluruh cabang {@code if/else} (Whitebox).</li>
 *         </ul>
 *     </li>
 * </ul>
 */
public class LeadValidator {

    // Pola email standar: bagian lokal @ domain . TLD minimal 2 huruf.
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    // Pola WhatsApp: hanya angka penuh berawalan "+", "08", atau "62" (panjang total digit dicek 10-15 di isValidWhatsApp).
    private static final Pattern WHATSAPP_PATTERN = Pattern.compile(
            "^(\\+\\d+|(08|62)\\d+)$"
    );

    // ResolverStyle.STRICT dengan 'uuuu-MM-dd' menolak bulan > 12 maupun tanggal non-kalender seperti 30 Februari.
    private static final DateTimeFormatter STRICT_DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    /**
     * Memvalidasi seluruh field prospek B2B terhadap aturan {@code BR-01..04} dan mengembalikan daftar pesan
     * kesalahan dalam Bahasa Indonesia. Daftar kosong berarti seluruh validasi lolos.
     *
     * @param lead objek prospek yang akan divalidasi sebelum dikirim ke DAO
     * @return daftar pesan error validasi (kosong jika valid)
     */
    public List<String> validate(Lead lead) {
        List<String> errors = new ArrayList<>();
        if (lead == null) {
            errors.add("Data prospek tidak boleh kosong.");
            return errors;
        }

        // 1. Nama Perusahaan wajib diisi (SRS.TCRM.01-006, BR-01)
        if (isBlank(lead.getCompanyName())) {
            errors.add("Nama Perusahaan wajib diisi dan tidak boleh hanya berisi spasi.");
        }

        // 2. Minimal salah satu kontak (Email atau No. WhatsApp) wajib diisi & valid formatnya (SRS.TCRM.01-007, BR-01)
        String email = trimToNull(lead.getEmail());
        String whatsapp = trimToNull(lead.getWhatsapp());

        if (email == null && whatsapp == null) {
            errors.add("Minimal satu kontak (Email atau No. WhatsApp) wajib diisi.");
        } else {
            if (email != null && !EMAIL_PATTERN.matcher(email).matches()) {
                errors.add("Format Email tidak valid (contoh: nama@perusahaan.co.id).");
            }
            if (whatsapp != null && !isValidWhatsApp(whatsapp)) {
                errors.add("No. WhatsApp hanya boleh berisi angka dengan awalan +, 08, atau 62 serta panjang 10-15 digit.");
            }
        }

        // 3. Kategori Layanan & Status Pipeline wajib dipilih (SRS.TCRM.01-008, BR-04)
        if (lead.getServiceCategory() == null) {
            errors.add("Kategori Layanan wajib dipilih dari daftar standar Teknotama.");
        }

        LeadStatus status = lead.getStatus();
        if (status == null) {
            errors.add("Status Pipeline wajib dipilih.");
        }

        // 4. Tanggal Follow-Up wajib jika status aktif, boleh kosong jika Won/Lost, dan wajib kalender valid YYYY-MM-DD (SRS.TCRM.01-012, BR-02)
        String followupDate = trimToNull(lead.getFollowupDate());
        boolean isClosedStatus = status != null && status.isClosed();
        if (followupDate == null) {
            if (status != null && !isClosedStatus) {
                errors.add("Tanggal Follow-Up wajib diisi untuk prospek aktif (selain status Won/Lost).");
            }
        } else if (!isValidIsoDate(followupDate)) {
            errors.add("Tanggal Follow-Up harus menggunakan format YYYY-MM-DD yang valid (contoh: 2026-12-05).");
        }

        return errors;
    }

    /** Memeriksa keabsahan awalan nomor WhatsApp ({@code +}, {@code 08}, {@code 62}) dan panjang 10–15 digit angka. */
    public boolean isValidWhatsApp(String value) {
        if (isBlank(value)) {
            return false;
        }
        String trimmed = value.trim();
        if (!WHATSAPP_PATTERN.matcher(trimmed).matches()) {
            return false;
        }
        String digitsOnly = trimmed.startsWith("+") ? trimmed.substring(1) : trimmed;
        int len = digitsOnly.length();
        return len >= 10 && len <= 15;
    }

    /** Memeriksa keabsahan tanggal kalender ISO-8601 ({@code YYYY-MM-DD}) menggunakan parser ketat {@link ResolverStyle#STRICT}. */
    public boolean isValidIsoDate(String value) {
        if (isBlank(value)) {
            return false;
        }
        try {
            LocalDate.parse(value.trim(), STRICT_DATE_FORMAT);
            return true;
        } catch (DateTimeParseException ex) {
            return false;
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static String trimToNull(String s) {
        if (s == null) {
            return null;
        }
        String trimmed = s.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
