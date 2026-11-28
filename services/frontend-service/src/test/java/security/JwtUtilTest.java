package security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class JwtUtilTest {
    private static final String SECRET = "test-secret-that-is-at-least-32-bytes-long";
    private final JwtUtil jwt = new JwtUtil(SECRET);

    @Test
    void validTokenReturnsEmail() {
        String token = jwt.issue("ridham@example.com", System.currentTimeMillis());
        assertEquals("ridham@example.com", jwt.verify(token));
    }

    @Test
    void expiredTokenIsRejected() {
        long twoHoursAgo = System.currentTimeMillis() - 2 * JwtUtil.TTL_MS;
        assertNull(jwt.verify(jwt.issue("ridham@example.com", twoHoursAgo)));
    }

    @Test
    void tamperedTokenIsRejected() {
        String token = jwt.issue("ridham@example.com", System.currentTimeMillis());
        char last = token.charAt(token.length() - 1);
        String tampered = token.substring(0, token.length() - 1) + (last == 'A' ? 'B' : 'A');
        assertNull(jwt.verify(tampered));
    }

    @Test
    void tokenSignedWithAnotherSecretIsRejected() {
        JwtUtil other = new JwtUtil("a-completely-different-secret-of-32-bytes!");
        assertNull(jwt.verify(other.issue("ridham@example.com", System.currentTimeMillis())));
    }

    @Test
    void garbageIsRejected() {
        assertNull(jwt.verify(null));
        assertNull(jwt.verify(""));
        assertNull(jwt.verify("not.a.token"));
    }

    @Test
    void shortSecretIsRefused() {
        assertThrows(IllegalStateException.class, () -> new JwtUtil("too-short"));
        assertThrows(IllegalStateException.class, () -> new JwtUtil(null));
    }
}
