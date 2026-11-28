package security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

/**
 * Issues and checks the signed login tokens (JWT, HS256) shared by all services.
 * Every service reads the same JWT_SECRET, so a token from User Management is
 * accepted by Budget, Debt, Reports and Tips, and Frontend without a database call.
 */
public class JwtUtil {
    public static final long TTL_MS = 60L * 60 * 1000; // tokens expire after 1 hour

    private final Key key;

    public JwtUtil(String secret) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("JWT_SECRET must be at least 32 bytes");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /** Built from the JWT_SECRET environment variable. */
    public static JwtUtil fromEnv() {
        return new JwtUtil(System.getenv("JWT_SECRET"));
    }

    public String issue(String email, long nowMs) {
        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date(nowMs))
                .setExpiration(new Date(nowMs + TTL_MS))
                .signWith(key)
                .compact();
    }

    /** Returns the email inside a valid, unexpired token, or null if the token is bad. */
    public String verify(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        try {
            Claims claims = Jwts.parserBuilder().setSigningKey(key).build()
                    .parseClaimsJws(token).getBody();
            return claims.getSubject();
        } catch (JwtException | IllegalArgumentException | ClassCastException e) {
            // ClassCastException: jjwt 0.11 throws it for input that isn't JSON inside
            return null;
        }
    }
}
