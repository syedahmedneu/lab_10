package com.mycompany.lab_10.util;

import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Salted PBKDF2 password hashing. Stored form is {@code iterations:salt:hash} in Base64.
 *
 * @author syedahmed
 * @version 1.0
 */
public final class PasswordHasher {

    private static final int ITERATIONS = 65_536;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHasher() {
    }

    /**
     * @param password clear text
     * @return stored hash string
     */
    public static String hash(String password) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return ITERATIONS + ":" + Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(derive(password, salt, ITERATIONS));
    }

    /**
     * @param password clear text to check
     * @param stored   value produced by {@link #hash(String)}
     * @return true when the password matches
     */
    public static boolean matches(String password, String stored) {
        String[] p = stored.split(":");
        if (p.length != 3) {
            return false;
        }
        byte[] expected = Base64.getDecoder().decode(p[2]);
        byte[] actual = derive(password, Base64.getDecoder().decode(p[1]), Integer.parseInt(p[0]));
        return java.security.MessageDigest.isEqual(expected, actual);
    }

    private static byte[] derive(String password, byte[] salt, int iterations) {
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(new PBEKeySpec(password.toCharArray(), salt, iterations, 256)).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
