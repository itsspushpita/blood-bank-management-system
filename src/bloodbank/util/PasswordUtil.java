package bloodbank.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Generates SHA-256 hashes for passwords. Only the hash is stored in the database.
 */
public class PasswordUtil {

    public static String hash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(password.getBytes("UTF-8"));

            StringBuilder result = new StringBuilder();
            for (byte b : bytes) {
                result.append(String.format("%02x", b));
            }
            return result.toString();

        } catch (NoSuchAlgorithmException | java.io.UnsupportedEncodingException e) {
            throw new RuntimeException("Could not hash the password.", e);
        }
    }
}
