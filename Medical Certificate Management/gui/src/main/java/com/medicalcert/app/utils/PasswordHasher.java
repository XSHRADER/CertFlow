package com.medicalcert.app.utils;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Salted PBKDF2-HMAC-SHA256 password hashes, stored as {@code pbkdf2$<iterations>$<salt>$<hash>}.
 * Uses only the JDK, so there is no extra dependency to ship.
 */
public final class PasswordHasher {

    private static final String PREFIX = "pbkdf2$";
    private static final int ITERATIONS = 600_000; // OWASP's recommendation for PBKDF2-HMAC-SHA256
    private static final SecureRandom RANDOM = new SecureRandom();
    // No 0/O or 1/l/I, so a password read out loud or copied by hand is not mistyped.
    private static final String TEMP_ALPHABET = "abcdefghjkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private PasswordHasher() {
    }

    public static String hash(String password) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        Base64.Encoder b64 = Base64.getEncoder();
        return PREFIX + ITERATIONS + "$" + b64.encodeToString(salt) + "$"
                + b64.encodeToString(derive(password, salt, ITERATIONS));
    }

    /** False for a wrong password and for anything that is not a hash this class wrote. */
    public static boolean verify(String password, String stored) {
        if (password == null || !isHashed(stored)) {
            return false;
        }
        String[] parts = stored.split("\\$");
        if (parts.length != 4) {
            return false;
        }
        try {
            int iterations = Integer.parseInt(parts[1]);
            Base64.Decoder b64 = Base64.getDecoder();
            byte[] expected = b64.decode(parts[3]);
            return MessageDigest.isEqual(derive(password, b64.decode(parts[2]), iterations), expected);
        } catch (IllegalArgumentException malformed) {
            return false;
        }
    }

    public static boolean isHashed(String stored) {
        return stored != null && stored.startsWith(PREFIX);
    }

    /** A random 10-character password for a newly created account. */
    public static String temporaryPassword() {
        StringBuilder password = new StringBuilder(10);
        for (int i = 0; i < 10; i++) {
            password.append(TEMP_ALPHABET.charAt(RANDOM.nextInt(TEMP_ALPHABET.length())));
        }
        return password.toString();
    }

    private static byte[] derive(String password, byte[] salt, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("PBKDF2 is not available in this JDK", exception);
        }
    }

    /** Prints the hash of a password, for ADMIN_PASSWORD_HASH in gui/.env. */
    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java -cp target/classes com.medicalcert.app.utils.PasswordHasher <password>");
            System.exit(2);
        }
        System.out.println(hash(args[0]));
        System.err.println("Put it in gui/.env as ADMIN_PASSWORD_HASH=<the line above>");
    }
}
