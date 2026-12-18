package com.teknotama.crm.model;

import java.util.Objects;

/**
 * Entitas POJO yang merepresentasikan akun anggota Tim Marketing PT Teknotama Prakarsa Mulia
 * (Pengguna A &amp; Pengguna B) pada tabel {@code users}.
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

    public String getDisplayName() {
        if (fullName != null && !fullName.isBlank()) {
            return fullName.trim();
        }
        return username != null ? username.trim() : "-";
    }

    @Override
    public String toString() {
        if (username != null && !username.isBlank()) {
            return getDisplayName() + " (" + username + ")";
        }
        return getDisplayName();
    }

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
