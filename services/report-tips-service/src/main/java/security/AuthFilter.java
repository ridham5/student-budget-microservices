package security;

import java.io.IOException;
import java.security.Principal;
import javax.annotation.Priority;
import javax.ws.rs.ForbiddenException;
import javax.ws.rs.Priorities;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import javax.ws.rs.ext.Provider;

/**
 * Rejects any request without a valid "Authorization: Bearer TOKEN" header (401)
 * and makes the logged-in email available to the resources through SecurityContext.
 */
@Provider
@Priority(Priorities.AUTHENTICATION)
public class AuthFilter implements ContainerRequestFilter {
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

    @Override
    public void filter(ContainerRequestContext request) throws IOException {
        String email = emailFrom(request.getHeaderString(HttpHeaders.AUTHORIZATION));
        if (email == null) {
            request.abortWith(Response.status(Response.Status.UNAUTHORIZED).build());
            return;
        }
        final String user = email;
        final boolean secure = request.getSecurityContext() != null && request.getSecurityContext().isSecure();
        request.setSecurityContext(new SecurityContext() {
            @Override public Principal getUserPrincipal() { return () -> user; }
            @Override public boolean isUserInRole(String role) { return false; }
            @Override public boolean isSecure() { return secure; }
            @Override public String getAuthenticationScheme() { return "Bearer"; }
        });
    }

    /** The email in a "Bearer TOKEN" header, or null if the header or token is missing or bad. */
    static String emailFrom(String header) {
        if (header == null || !header.startsWith("Bearer ")) {
            return null;
        }
        return jwt().verify(header.substring("Bearer ".length()).trim());
    }

    /** Throws 403 unless the request acts on the logged-in user's own data. */
    public static void requireSelf(SecurityContext context, String email) {
        if (context == null || context.getUserPrincipal() == null
                || email == null || !email.equalsIgnoreCase(context.getUserPrincipal().getName())) {
            throw new ForbiddenException();
        }
    }
}
