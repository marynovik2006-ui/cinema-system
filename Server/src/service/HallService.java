package service;

import db.DatabaseManager;
import java.sql.*;

public class HallService {
    private final DatabaseManager dbManager;

    public HallService(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public String getAllHalls() {
        StringBuilder sb = new StringBuilder("HALLS:");
        String sql = "SELECT name FROM halls WHERE is_blocked = FALSE";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                if (sb.length() > 6) sb.append(";");
                sb.append(rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "ERROR";
        }
        return sb.toString();
    }

    public String getAllHallsFull() {
        StringBuilder sb = new StringBuilder("HALLS:");
        String sql = "SELECT hall_id, name, rows_count, seats_per_row, type, is_blocked FROM halls";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                if (sb.length() > 6) sb.append(";");
                sb.append(rs.getInt("hall_id")).append("|")
                        .append(rs.getString("name")).append("|")
                        .append(rs.getInt("rows_count")).append("|")
                        .append(rs.getInt("seats_per_row")).append("|")
                        .append(rs.getString("type")).append("|")
                        .append(rs.getBoolean("is_blocked") ? "Заблокирован" : "Доступен");
            }
            System.out.println("getAllHallsFull возвращает: " + sb.toString());
        } catch (SQLException e) {
            e.printStackTrace();
            return "ERROR";
        }
        return sb.toString();
    }

    public String addHall(String name, int rows, int seats, String type, boolean blocked) {
        String sql = "INSERT INTO halls (name, rows_count, seats_per_row, type, is_blocked) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            pstmt.setInt(2, rows);
            pstmt.setInt(3, seats);
            pstmt.setString(4, type);
            pstmt.setBoolean(5, blocked);
            pstmt.executeUpdate();
            return "HALL_ADDED";

        } catch (SQLException e) {
            e.printStackTrace();
            return "ERROR: " + e.getMessage();
        }
    }

    public String toggleHallBlock(int hallId) {
        String sql = "UPDATE halls SET is_blocked = NOT is_blocked WHERE hall_id = ?";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, hallId);
            pstmt.executeUpdate();
            return "OK";

        } catch (SQLException e) {
            e.printStackTrace();
            return "ERROR";
        }
    }
}