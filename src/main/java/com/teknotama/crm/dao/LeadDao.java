package com.teknotama.crm.dao;

import com.teknotama.crm.model.FollowupLog;
import com.teknotama.crm.model.Lead;
import com.teknotama.crm.model.LeadStatus;

import java.sql.SQLException;
import java.util.List;

/**
 * <h2>Kontrak DAO Manajemen Prospek B2B ({@code leads})</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 3 — Data Access Interface ({@code com.teknotama.crm.dao}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-001} s.d. {@code UR.TCRM.01-007}, {@code NFR.TCRM.01-004} (isolasi antarmuka DAO untuk pengujian JUnit 5).</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-003..010}, {@code SRS.TCRM.01-014..018}, {@code UC-01} s.d. {@code UC-06}.</li>
 *     <li><b>Traceability SDD:</b> Section 4.2, Section 5.2.3.2 (Contracts).</li>
 *     <li><b>Sintaks &amp; Konsep Java Kunci:</b>
 *         Kontrak antarmuka CRUD + pencarian tersinkronisasi sehingga lapisan UI cukup memanggil metode abstrak
 *         tanpa mengetahui detail dialek SQL di belakangnya.</li>
 * </ul>
 */
public interface LeadDao {

    /**
     * Mengambil seluruh daftar prospek B2B, diurutkan default dari prospek aktif dengan
     * jadwal follow-up terdekat/terlewat di bagian atas ({@code SRS.TCRM.01-004}).
     *
     * @return daftar objek {@link Lead} beserta nama pemilik/pengubah hasil {@code JOIN users}
     * @throws SQLException bila terjadi kesalahan akses basis data
     */
    List<Lead> findAll() throws SQLException;

    /**
     * Mencari dan menyaring prospek secara case-insensitive berdasarkan kata kunci (perusahaan, PIC, atau lokasi)
     * dikombinasikan dengan filter status pipeline opsional ({@code SRS.TCRM.01-017..018}).
     *
     * @param query        kata kunci pencarian (boleh null/kosong)
     * @param statusFilter filter status pipeline (null berarti semua status)
     * @return daftar prospek yang memenuhi kriteria dengan urutan prioritas tetap terjaga
     * @throws SQLException bila terjadi kesalahan akses basis data
     */
    List<Lead> searchAndFilter(String query, LeadStatus statusFilter) throws SQLException;

    /**
     * Menyimpan prospek B2B baru ke basis data dan mengisi ID hasil auto-increment ({@code SRS.TCRM.01-005..008}).
     *
     * @param lead data prospek baru yang telah lolos validasi {@code LeadValidator}
     * @return objek {@link Lead} yang tersimpan beserta ID baru
     * @throws SQLException bila terjadi kesalahan penyimpanan
     */
    Lead insert(Lead lead) throws SQLException;

    /**
     * Memperbarui seluruh data, status tahapan, kendala, dokumentasi, dan audit {@code updated_by}/{@code updated_at}
     * berdasarkan ID ({@code SRS.TCRM.01-009}).
     *
     * @param lead objek prospek dengan perubahan terbaru
     * @return {@code true} jika baris ditemukan dan berhasil diperbarui
     * @throws SQLException bila terjadi kesalahan pembaruan
     */
    boolean update(Lead lead) throws SQLException;

    /**
     * Menyimpan prospek (insert baru atau update) beserta seluruh log follow-up baru ke {@code followup_logs}
     * secara atomik dalam satu transaksi JDBC ({@code COMMIT}/{@code ROLLBACK}) agar tidak menimbulkan baris duplikat
     * bila salah satu penulisan log gagal ({@code SRS.TCRM.01-005..013}).
     *
     * @param lead    data prospek ({@code id <= 0} untuk insert baru, {@code id > 0} untuk update)
     * @param newLogs daftar log follow-up baru yang menyertai penyimpanan prospek (boleh null/kosong)
     * @return objek {@link Lead} beserta ID persisten
     * @throws SQLException bila terjadi kesalahan penyimpanan (seluruh perubahan di-rollback)
     */
    Lead saveWithLogs(Lead lead, List<FollowupLog> newLogs) throws SQLException;

    /**
     * Menghapus satu prospek berdasarkan ID (turut menghapus {@code followup_logs} dan metadata {@code lead_attachments}
     * terkait via {@code ON DELETE CASCADE}, {@code SRS.TCRM.01-010}).
     *
     * @param id ID baris prospek yang akan dihapus
     * @return {@code true} jika baris berhasil dihapus
     * @throws SQLException bila terjadi kesalahan penghapusan
     */
    boolean delete(long id) throws SQLException;
}
