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
 * Validator aturan bisnis untuk entitas {@link Lead}.
 * Dipisahkan dari komponen UI agar mudah diuji melalui unit test JUnit 5.
 */
public class LeadValidator {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private static final Pattern WHATSAPP_PATTERN = Pattern.compile(
            "^(\\+\\d+|(08|62)\\d+)$"
    );

    private static final DateTimeFormatter STRICT_DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    /**
     * Memvalidasi seluruh field prospek B2B dan mengembalikan daftar pesan kesalahan
     * dalam bahasa Indonesia. Jika daftar kosong, data dianggap valid.
     *
     * @param lead objek prospek yang akan divalidasi
     * @return daftar pesan error validasi (kosong jika valid)
     */
    public List<String> validate(Lead lead) {
        List<String> errors = new ArrayList<>();
        if (lead == null) {
            errors.add("Data prospek tidak boleh kosong.");
            return errors;
        }

        // 1. Nama Perusahaan wajib diisi
        if (isBlank(lead.getCompanyName())) {
            errors.add("Nama Perusahaan wajib diisi dan tidak boleh hanya berisi spasi.");
        }

        // 2. Minimal salah satu kontak (Email atau No. WhatsApp) wajib diisi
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

        // 3. Kategori Layanan & Status Pipeline wajib dipilih
        if (lead.getServiceCategory() == null) {
            errors.add("Kategori Layanan wajib dipilih dari daftar standar Teknotama.");
        }

        LeadStatus status = lead.getStatus();
        if (status == null) {
            errors.add("Status Pipeline wajib dipilih.");
        }

        // 4. Tanggal Follow-Up wajib diisi jika status belum Won/Lost dan harus YYYY-MM-DD valid
        String followupDate = trimToNull(lead.getFollowupDate());
        boolean isClosedStatus = status == LeadStatus.WON || status == LeadStatus.LOST;
        if (followupDate == null) {
            if (status != null && !isClosedStatus) {
                errors.add("Tanggal Follow-Up wajib diisi untuk prospek aktif (selain status Won/Lost).");
            }
        } else if (!isValidIsoDate(followupDate)) {
            errors.add("Tanggal Follow-Up harus menggunakan format YYYY-MM-DD yang valid (contoh: 2026-12-05).");
        }

        return errors;
    }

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
