package com.teknotama.crm.dao;

import com.teknotama.crm.model.Lead;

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
     * Menyimpan prospek B2B baru ke basis data dan mengisi ID hasil auto-increment.
     *
     * @param lead data prospek baru yang telah tervalidasi
     * @return objek {@link Lead} yang tersimpan beserta ID
     * @throws SQLException bila terjadi kesalahan penyimpanan
     */
    Lead insert(Lead lead) throws SQLException;
}
