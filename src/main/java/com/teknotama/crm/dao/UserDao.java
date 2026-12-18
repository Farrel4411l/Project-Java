package com.teknotama.crm.dao;

import com.teknotama.crm.model.User;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * <h2>Kontrak DAO Manajemen Pengguna Tim Marketing ({@code users})</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 3 — Data Access Interface ({@code com.teknotama.crm.dao}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-001} (login multi-user), {@code UR.TCRM.01-002}, {@code NFR.TCRM.01-004} (testability antarmuka terpisah).</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-001}, {@code SRS.TCRM.01-002} ({@code LoginDialog}), {@code SRS.TCRM.01-005} (dropdown {@code assigned_to}), {@code UC-01}.</li>
 *     <li><b>Traceability SDD:</b> Section 4.1 (Tabel {@code users}), Section 5.2.3.2 (DAO Abstractions).</li>
 *     <li><b>Sintaks &amp; Konsep Java Kunci:</b>
 *         Prinsip <i>Dependency Inversion / Program to an Interface</i>: UI ({@code LoginDialog}, {@code MainFrame})
 *         bergantung pada {@code interface UserDao} bukan kelas konkret, disertai {@code Optional&lt;User&gt;}
 *         agar kasus username tidak ditemukan aman tanpa {@code null}.</li>
 * </ul>
 */
public interface UserDao {

    /** Mencari pengguna secara case-insensitive berdasarkan {@code username} untuk proses login ({@code SRS.TCRM.01-002}). */
    Optional<User> findByUsername(String username) throws SQLException;

    /** Mengambil satu akun pengguna berdasarkan Primary Key {@code id}. */
    Optional<User> findById(long id) throws SQLException;

    /** Memuat seluruh daftar anggota Tim Marketing untuk dropdown PIC Sales di {@code LeadFormDialog}. */
    List<User> findAllUsers() throws SQLException;

    /** Menyimpan akun pengguna baru beserta hash kata sandi dan mengisi ID hasil auto-increment. */
    User insert(User user) throws SQLException;

    /**
     * Memastikan akun default Pengguna A (Pak Bram Bravo) dan Pengguna B (Tim Marketing B)
     * tersedia apabila tabel {@code users} masih kosong saat peluncuran perdana.
     */
    void seedDefaultUsersIfEmpty() throws SQLException;
}
