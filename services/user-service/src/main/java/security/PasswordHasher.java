package security;

import org.mindrot.jbcrypt.BCrypt;

/** Hashes passwords with bcrypt (salted, deliberately slow) so the database never stores them in plain text. */
public class PasswordHasher {
    private static final int COST = 12; // 2^12 rounds: slow for attackers, ~0.25 s per login for users

    public static String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(COST));
    }

    public static boolean matches(String password, String storedHash) {
        if (password == null || storedHash == null || !storedHash.startsWith("$2")) {
            return false;
        }
        try {
            return BCrypt.checkpw(password, storedHash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
