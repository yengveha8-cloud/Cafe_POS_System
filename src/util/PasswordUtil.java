package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public class PasswordUtil {

    private PasswordUtil() { }

    /** Random text added to the password before hashing. */
    public static String generateSalt() {
        byte[] b = new byte[8];
        new SecureRandom().nextBytes(b);
        return toHex(b);
    }

    /** SHA-256 of (salt + password) as a 64-character hex string. */
    public static String hash(String salt, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return toHex(md.digest((salt + password).getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean verify(String salt, String password, String storedHash) {
        return hash(salt, password).equals(storedHash);
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte x : bytes) sb.append(String.format("%02x", x));
        return sb.toString();
    }
}
