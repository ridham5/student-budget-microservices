package helper;

/** What a successful login returns: who you are and a signed token for the other services. Never the password. */
public class LoginResponse {
    private final String email;
    private final String token;

    public LoginResponse(String email, String token) {
        this.email = email;
        this.token = token;
    }

    public String getEmail() { return email; }
    public String getToken() { return token; }
}
