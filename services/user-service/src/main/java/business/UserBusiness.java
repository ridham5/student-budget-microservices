package business;

import helper.LoginResponse;
import persistence.User_CRUD;
import security.JwtUtil;
import security.PasswordHasher;

public class UserBusiness {
    public static final int MIN_PASSWORD_LENGTH = 8;

    private static JwtUtil jwt;

    private static synchronized JwtUtil jwt() {
        if (jwt == null) {
            jwt = JwtUtil.fromEnv();
        }
        return jwt;
    }

    /** Lets tests supply their own key. */
    static synchronized void use(JwtUtil util) {
        jwt = util;
    }

    public static boolean isValidRegistration(String email, String password) {
        return email != null && email.contains("@") && email.trim().length() >= 3
                && password != null && password.length() >= MIN_PASSWORD_LENGTH;
    }

    public static boolean registerUser(String email, String password) {
        if (!isValidRegistration(email, password)) {
            return false;
        }
        return User_CRUD.createUser(email.trim().toLowerCase(), PasswordHasher.hash(password));
    }

    /** Returns a token when the email and password match, otherwise null. */
    public static LoginResponse loginUser(String email, String password) {
        if (email == null || password == null) {
            return null;
        }
        String normalized = email.trim().toLowerCase();
        String storedHash = User_CRUD.findPasswordHash(normalized);
        return login(normalized, password, storedHash, System.currentTimeMillis());
    }

    /** The decision itself, separated from the database so it can be unit tested. */
    static LoginResponse login(String email, String password, String storedHash, long nowMs) {
        if (!PasswordHasher.matches(password, storedHash)) {
            return null;
        }
        return new LoginResponse(email, jwt().issue(email, nowMs));
    }
}
