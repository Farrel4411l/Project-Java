package com.teknotama.crm.dao;

import com.teknotama.crm.model.Lead;
import com.teknotama.crm.model.LeadStatus;

import java.sql.SQLException;
import java.util.List;

/**
 * Kontrak Data Access Object (DAO) untuk pengelolaan data prospek B2B pada tabel {@code leads}.
 */
public interface LeadDao {

    /**
     * Mengambil seluruh daftar prospek B2B, diurutkan default dari prospek aktif dengan
     * jadwal follow-up terdekat hingga input terbaru di bagian atas.
     *
     * @return daftar objek {@link Lead}
     * @throws SQLException bila terjadi kesalahan akses basis data
     */
    List<Lead> findAll() throws SQLException;

    /**
     * Mencari dan menyaring prospek berdasarkan kata kunci (perusahaan, PIC, atau lokasi)
     * serta status pipeline opsional.
     *
     * @param query        kata kunci pencarian (boleh null/kosong)
     * @param statusFilter filter status pipeline (null berarti semua status)
     * @return daftar prospek yang memenuhi kriteria
     * @throws SQLException bila terjadi kesalahan akses basis data
     */
    List<Lead> searchAndFilter(String query, LeadStatus statusFilter) throws SQLException;

    /**
     * Menyimpan prospek B2B baru ke basis data dan mengisi ID hasil auto-increment.
     *
     * @param lead data prospek baru yang telah tervalidasi
     * @return objek {@link Lead} yang tersimpan beserta ID
     * @throws SQLException bila terjadi kesalahan penyimpanan
     */
    Lead insert(Lead lead) throws SQLException;

    /**
     * Memperbarui seluruh data dan tahapan status prospek B2B berdasarkan ID.
     *
     * @param lead objek prospek dengan perubahan terbaru
     * @return {@code true} jika baris ditemukan dan diperbarui
     * @throws SQLException bila terjadi kesalahan pembaruan
     */
    boolean update(Lead lead) throws SQLException;

    /**
     * Menghapus satu prospek berdasarkan ID.
     *
     * @param id ID baris prospek yang akan dihapus
     * @return {@code true} jika baris berhasil dihapus
     * @throws SQLException bila terjadi kesalahan penghapusan
     */
    boolean delete(long id) throws SQLException;
}
