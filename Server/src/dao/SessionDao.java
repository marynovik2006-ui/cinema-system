package dao;

import db.DatabaseManager;
import java.sql.*;
import java.util.*;

public class SessionDao {
    private final DatabaseManager db;

    public SessionDao(DatabaseManager db) {
        this.db = db;
    }

    public String getSessionsByFilm(int filmId) {
        StringBuilder sb = new StringBuilder("SESSIONS:");
        String sql = "SELECT s.session_id, h.name, s.start_time, s.price " +
                "FROM sessions s " +
                "JOIN halls h ON s.hall_id = h.hall_id " +
                "WHERE s.film_id = ? AND s.start_time > NOW() " +
                "ORDER BY s.start_time";

        try (Connection conn = db.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, filmId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                if (sb.length() > 9) sb.append(";");

                sb.append(rs.getInt("session_id")).append("|")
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
