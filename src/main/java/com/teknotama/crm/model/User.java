package com.teknotama.crm.model;

import java.util.Objects;

/**
 * <h2>Entitas Model Akun Tim Marketing ({@code users})</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 3 — Domain Model ({@code com.teknotama.crm.model}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-001} (autentikasi Pengguna A &amp; B), {@code UR.TCRM.01-002} (penanggung jawab prospek).</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-002}, {@code SRS.TCRM.01-005}, {@code SRS.TCRM.01-009}.</li>
 *     <li><b>Traceability SDD:</b> Section 4.1 (Tabel {@code users}), Section 5.2.3.1, Section 6.1.1 (Kardinalitas 1:0..*).</li>
 *     <li><b>Sintaks &amp; Konsep Java Kunci:</b>
 *         POJO (*Plain Old Java Object*) dengan enkapsulasi private fields,
 *         {@code instanceof User other} (Java 16+ *Pattern Matching for instanceof*),
 *         serta kontrak {@code equals}/{@code hashCode} berbasis {@code id} agar komponen
 *         {@code JComboBox&lt;User&gt;} di {@code LeadFormDialog} dapat mencocokkan objek pengguna terpilih dengan akurat.</li>
 * </ul>
 */
public class User {

    private long id;
    private String username;
    private String fullName;
    private String email;
    private String passwordHash;
    private String role;
    private String createdAt;

    public User() {
        this.role = "Marketing";
    }

    public User(long id, String username, String fullName, String email, String passwordHash, String role) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = (role == null || role.isBlank()) ? "Marketing" : role.trim();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    /** Mengembalikan nama lengkap pengguna untuk tampilan UI &amp; audit riwayat. */
    public String getDisplayName() {
        if (fullName != null && !fullName.isBlank()) {
            return fullName.trim();
        }
        return username != null ? username.trim() : "-";
    }

    /** Dipanggil otomatis oleh Swing {@code JComboBox&lt;User&gt;} untuk merender label pilihan dropdown. */
    @Override
    public String toString() {
        if (username != null && !username.isBlank()) {
            return getDisplayName() + " (" + username + ")";
        }
        return getDisplayName();
    }

    // Pattern matching instanceof (Java 17) menyederhanakan pengecekan tipe sekaligus casting menjadi 'other'.
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof User other)) {
            return false;
        }
        if (this.id > 0 && other.id > 0) {
            return this.id == other.id;
        }
        return Objects.equals(this.username, other.username);
    }

    @Override
    public int hashCode() {
        return id > 0 ? Long.hashCode(id) : Objects.hashCode(username);
    }
}
