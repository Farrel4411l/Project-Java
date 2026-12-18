package com.teknotama.crm.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Whitebox unit test untuk {@link PasswordHasher} (PBKDF2WithHmacSHA256 + salt acak).
 */
class PasswordHasherTest {

    @Test
    void hashAndVerifyShouldWorkWithSaltedPbkdf2() {
        String h1 = PasswordHasher.hash("teknotama123");
        String h2 = PasswordHasher.hash("teknotama123");

        assertTrue(h1.startsWith("pbkdf2_sha256$"));
        assertNotEquals(h1, h2, "Salt acak harus menghasilkan hash berbeda untuk sandi yang sama");
        assertTrue(PasswordHasher.verify("teknotama123", h1));
        assertTrue(PasswordHasher.verify("teknotama123", h2));
        assertFalse(PasswordHasher.verify("salah", h1));
        assertFalse(PasswordHasher.verify("", h1));
        assertFalse(PasswordHasher.verify("teknotama123", "plaintext"));
        assertFalse(PasswordHasher.verify("teknotama123", null));
    }

    @Test
    void hashBlankOrNullShouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(""));
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(null));
    }
}
