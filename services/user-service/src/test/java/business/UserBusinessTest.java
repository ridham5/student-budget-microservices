package business;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import helper.LoginResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import security.JwtUtil;
import security.PasswordHasher;

class UserBusinessTest {
    private final JwtUtil jwt = new JwtUtil("test-secret-that-is-at-least-32-bytes-long");

    @BeforeEach
    void setUp() {
        UserBusiness.use(jwt);
    }

    @Test
    void correctPasswordGetsATokenForThatUser() {
        String hash = PasswordHasher.hash("correct horse");
        LoginResponse login = UserBusiness.login("ridham@example.com", "correct horse", hash, System.currentTimeMillis());
        assertNotNull(login);
        assertEquals("ridham@example.com", login.getEmail());
        assertEquals("ridham@example.com", jwt.verify(login.getToken()));
    }

    @Test
    void wrongPasswordOrUnknownUserGetsNothing() {
        String hash = PasswordHasher.hash("correct horse");
        assertNull(UserBusiness.login("ridham@example.com", "wrong", hash, System.currentTimeMillis()));
        assertNull(UserBusiness.login("nobody@example.com", "anything", null, System.currentTimeMillis()));
    }

    @Test
    void registrationRules() {
        assertTrue(UserBusiness.isValidRegistration("ridham@example.com", "12345678"));
        assertFalse(UserBusiness.isValidRegistration("ridham@example.com", "1234567"));
        assertFalse(UserBusiness.isValidRegistration("not-an-email", "12345678"));
        assertFalse(UserBusiness.isValidRegistration(null, "12345678"));
        assertFalse(UserBusiness.isValidRegistration("ridham@example.com", null));
    }
}
