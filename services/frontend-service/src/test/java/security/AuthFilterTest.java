package security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.Principal;
import javax.ws.rs.ForbiddenException;
import javax.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuthFilterTest {
    private final JwtUtil jwt = new JwtUtil("test-secret-that-is-at-least-32-bytes-long");

    @BeforeEach
    void setUp() {
        AuthFilter.use(jwt);
    }

    @Test
    void acceptsValidBearerToken() {
        String token = jwt.issue("ridham@example.com", System.currentTimeMillis());
        assertEquals("ridham@example.com", AuthFilter.emailFrom("Bearer " + token));
    }

    @Test
    void rejectsMissingOrMalformedHeader() {
        assertNull(AuthFilter.emailFrom(null));
        assertNull(AuthFilter.emailFrom(""));
        assertNull(AuthFilter.emailFrom("Basic abc"));
        assertNull(AuthFilter.emailFrom("Bearer not-a-token"));
    }

    @Test
    void requireSelfAllowsOwnDataOnly() {
        SecurityContext ctx = contextFor("ridham@example.com");
        AuthFilter.requireSelf(ctx, "ridham@example.com");
        AuthFilter.requireSelf(ctx, "RIDHAM@example.com");
        assertThrows(ForbiddenException.class, () -> AuthFilter.requireSelf(ctx, "someone@else.com"));
        assertThrows(ForbiddenException.class, () -> AuthFilter.requireSelf(ctx, null));
        assertThrows(ForbiddenException.class, () -> AuthFilter.requireSelf(null, "ridham@example.com"));
    }

    private static SecurityContext contextFor(String email) {
        return new SecurityContext() {
            @Override public Principal getUserPrincipal() { return () -> email; }
            @Override public boolean isUserInRole(String role) { return false; }
            @Override public boolean isSecure() { return false; }
            @Override public String getAuthenticationScheme() { return "Bearer"; }
        };
    }
}
