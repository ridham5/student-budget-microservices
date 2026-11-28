package persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class User_CRUD {
    /** Stores a new user; the password arrives already hashed. */
    public static boolean createUser(String email, String passwordHash) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("INSERT INTO users (email, password_hash) VALUES (?, ?)")) {
            stmt.setString(1, email);
            stmt.setString(2, passwordHash);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace(); // includes duplicate emails (UNIQUE constraint)
            return false;
        }
    }

    /** The stored bcrypt hash for this email, or null if there is no such user. */
    public static String findPasswordHash(String email) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT password_hash FROM users WHERE email = ?")) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("password_hash");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
