package com.sms.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * BCrypt password hashing utility configured as a Spring Core bean
 * in applicationContext.xml using constructor injection.
 *
 * BCrypt automatically generates a unique per-password random salt and applies
 * a configurable cost factor (log rounds), protecting against rainbow-table
 * and brute-force attacks.
 */
public class PasswordEncoder {

    private final int costFactor;

    /**
     * Constructs a BCrypt password encoder.
     *
     * @param costFactor BCrypt log rounds (between 4 and 31; recommended: 10-12)
     */
    public PasswordEncoder(int costFactor) {
        if (costFactor < 4 || costFactor > 31) {
            throw new IllegalArgumentException("BCrypt cost factor must be between 4 and 31.");
        }
        this.costFactor = costFactor;
    }

    public int getCostFactor() {
        return costFactor;
    }

    /**
     * Hashes a plaintext password using BCrypt with a fresh random salt.
     */
    public String encode(String rawPassword) {
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("Password must not be empty.");
        }
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(costFactor));
    }

    /**
     * Verifies a candidate plaintext password against a stored BCrypt hash.
     * Returns false safely on null, empty, or malformed hash values.
     */
    public boolean matches(String rawPassword, String encodedHash) {
        if (rawPassword == null || encodedHash == null || encodedHash.isBlank()) {
            return false;
        }
        if (!encodedHash.startsWith("$2a$") && !encodedHash.startsWith("$2b$") && !encodedHash.startsWith("$2y$")) {
            return false;
        }
        try {
            return BCrypt.checkpw(rawPassword, encodedHash);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
