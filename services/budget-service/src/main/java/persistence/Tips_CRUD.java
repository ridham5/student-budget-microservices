package persistence;

import helper.Tip;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Tips_CRUD {
    public static boolean insertTip(String email, String tip) {
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement("INSERT INTO tips (email, tip) VALUES (?, ?)")) {
            stmt.setString(1, email);
            stmt.setString(2, tip);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static List<Tip> fetchTips(String email) {
        List<Tip> tips = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM tips WHERE email = ? ORDER BY id DESC")) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                tips.add(new Tip(rs.getInt("id"), rs.getString("email"), rs.getString("tip")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tips;
    }
}
