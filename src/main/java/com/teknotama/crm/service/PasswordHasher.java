package com.teknotama.crm.service;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

/**
 * <h2>Layanan Hashing Kata Sandi Aman ({@code PBKDF2WithHmacSHA256})</h2>
 * <ul>
 *     <li><b>Lapisan Arsitektur:</b> Layer 2 — Security Service ({@code com.teknotama.crm.service}).</li>
 *     <li><b>Traceability URS:</b> {@code UR.TCRM.01-001}, {@code NFR.TCRM.01-001} (password pengguna wajib di-hash, dilarang plaintext).</li>
 *     <li><b>Traceability SRS:</b> {@code SRS.TCRM.01-002} (verifikasi kredensial {@code LoginDialog}), Bagian 5.3 (Security).</li>
 *     <li><b>Traceability SDD:</b> Section 4.1 ({@code users.password_hash}), Section 5.2.2.</li>
 *     <li><b>Sintaks &amp; Konsep Java Kunci:</b>
 *         <ul>
 *             <li>{@link SecureRandom} menghasilkan 16 byte salt acak unik per pengguna (kebal rainbow table).</li>
 *             <li>{@link SecretKeyFactory} algoritma {@code PBKDF2WithHmacSHA256} sebanyak {@code 65.536} iterasi
 *                 menghasilkan hash 256-bit langsung dengan JDK standar (tanpa library kripto eksternal tambahan).</li>
 *             <li>{@code spec.clearPassword()} menghapus array karakter sandi dari memori secepat mungkin.</li>
 *             <li>{@link MessageDigest#isEqual(byte[], byte[])} membandingkan byte hash dalam waktu konstan
 *                 (<i>constant-time comparison</i>) untuk mencegah <i>timing attack</i>.</li>
 *         </ul>
 *     </li>
 * </ul>
 */
public final class PasswordHasher {

    private static final String PREFIX = "pbkdf2_sha256";
    private static final int ITERATIONS = 65_536;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHasher() {
    }

    /**
     * Menghasilkan string hash berformat terstruktur {@code pbkdf2_sha256$iterasi$saltBase64$hashBase64}.
     *
     * @param rawPassword kata sandi plaintext masukan pengguna
     * @return hash siap simpan ke kolom {@code users.password_hash}
     */
    public static String hash(String rawPassword) {
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("Kata sandi tidak boleh kosong.");
        }
        // Buat 16-byte salt acak yang berbeda meski dua user memakai kata sandi yang sama.
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] derived = derive(rawPassword.toCharArray(), salt, ITERATIONS);
        return PREFIX
                + "$" + ITERATIONS
                + "$" + Base64.getEncoder().encodeToString(salt)
                + "$" + Base64.getEncoder().encodeToString(derived);
    }

    /**
     * Memverifikasi kecocokan kata sandi plaintext terhadap hash tersimpan pada kolom {@code password_hash}.
     */
    public static boolean verify(String rawPassword, String storedHash) {
        if (rawPassword == null || rawPassword.isEmpty() || storedHash == null || storedHash.isBlank()) {
            return false;
        }
        // Format tersimpan: [0]=prefix, [1]=iterations, [2]=saltBase64, [3]=expectedHashBase64.
        String[] parts = storedHash.trim().split("\\$");
        if (parts.length != 4 || !PREFIX.equals(parts[0])) {
            return false;
        }
        try {
            int iterations = Integer.parseInt(parts[1]);
            if (iterations <= 0) {
                return false;
            }
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[3]);
            byte[] actualHash = derive(rawPassword.toCharArray(), salt, iterations);
            // Constant-time equality check agar waktu eksekusi tidak membocorkan kecocokan awalan byte.
            return MessageDigest.isEqual(expectedHash, actualHash);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static byte[] derive(char[] password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, KEY_BITS);
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return skf.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException ex) {
            throw new IllegalStateException("Algoritma PBKDF2WithHmacSHA256 tidak tersedia pada JVM.", ex);
        } finally {
            // Selalu bersihkan char[] password di blok finally walau gagal.
            spec.clearPassword();
        }
    }
}
