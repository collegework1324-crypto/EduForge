package com.eduforge.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;

public class PasswordUtil {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;

    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return bytesToHex(salt);
    }

    public static String hashPassword(String password, String salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), hexToBytes(salt), ITERATIONS, KEY_LENGTH);
            SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITHM);
            byte[] hash = skf.generateSecret(spec).getEncoded();
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Error hashing password with PBKDF2", e);
        }
    }

    public static boolean verifyPassword(String inputPassword, String salt, String storedHash) {
        if (inputPassword == null || salt == null || storedHash == null) {
            return false;
        }

        // 1. Verify using PBKDF2
        String computedPBKDF2 = hashPassword(inputPassword, salt);
        if (constantTimeEquals(computedPBKDF2, storedHash)) {
            return true;
        }

        // 2. Fallback check for legacy SHA-256 hashes during migration
        String legacyHash = hashLegacySHA256(inputPassword, salt);
        return constantTimeEquals(legacyHash, storedHash);
    }

    public static boolean isLegacyHash(String inputPassword, String salt, String storedHash) {
        if (inputPassword == null || salt == null || storedHash == null) {
            return false;
        }
        String legacyHash = hashLegacySHA256(inputPassword, salt);
        return constantTimeEquals(legacyHash, storedHash) && !constantTimeEquals(hashPassword(inputPassword, salt), storedHash);
    }

    private static String hashLegacySHA256(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(hexToBytes(salt));
            byte[] hashedPassword = md.digest(password.getBytes());
            return bytesToHex(hashedPassword);
        } catch (NoSuchAlgorithmException e) {
            return "";
        }
    }

    private static boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null || a.length() != b.length()) {
            return false;
        }
        byte[] aBytes = a.getBytes();
        byte[] bBytes = b.getBytes();
        return MessageDigest.isEqual(aBytes, bBytes);
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static byte[] hexToBytes(String hex) {
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                    + Character.digit(hex.charAt(i + 1), 16));
        }
        return data;
    }

    public static void main(String[] args) {
        String salt = "1234567890abcdef1234567890abcdef";
        System.out.println("Admin Hash: " + hashPassword("admin123", salt));
        System.out.println("Student Hash: " + hashPassword("student123", salt));
    }
}
