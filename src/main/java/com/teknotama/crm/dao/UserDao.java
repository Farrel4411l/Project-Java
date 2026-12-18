package com.teknotama.crm.dao;

import com.teknotama.crm.model.User;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Kontrak Data Access Object (DAO) untuk manajemen akun Tim Marketing pada tabel {@code users}.
 */
public interface UserDao {

    Optional<User> findByUsername(String username) throws SQLException;

    Optional<User> findById(long id) throws SQLException;

    List<User> findAllUsers() throws SQLException;

    User insert(User user) throws SQLException;

    /**
     * Memastikan akun default Pengguna A (Pak Bram Bravo) dan Pengguna B (Tim Marketing B)
     * tersedia apabila tabel {@code users} masih kosong.
     */
    void seedDefaultUsersIfEmpty() throws SQLException;
}
