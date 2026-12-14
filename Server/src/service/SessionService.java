package service;

import db.DatabaseManager;
import java.sql.*;

public class SessionService {
    private final DatabaseManager dbManager;

    public SessionService(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public String getSessionsByFilm(int filmId) {
        StringBuilder sb = new StringBuilder("SESSIONS:");
        String sql = "SELECT s.session_id, s.hall_id, h.name, s.start_time, s.price " +
                "FROM sessions s " +
                "JOIN halls h ON s.hall_id = h.hall_id " +
                "WHERE s.film_id = ? AND s.start_time > NOW() " +
                "ORDER BY s.start_time";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, filmId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                if (sb.length() > 9) sb.append(";");
                sb.append(rs.getInt("session_id")).append("|")
                        .append(rs.getInt("hall_id")).append("|")      // ← hallId
                        .append(rs.getString("name")).append("|")
                        .append(rs.getTimestamp("start_time")).append("|")
                        .append(rs.getDouble("price"));
            }
            System.out.println("getSessionsByFilm возвращает: " + sb.toString());
        } catch (SQLException e) {
            e.printStackTrace();
            return "ERROR";
        }
        return sb.toString();
    }
}
