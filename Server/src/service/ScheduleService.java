package service;

import db.DatabaseManager;
import java.sql.*;

public class ScheduleService {
    private final DatabaseManager dbManager;

    public ScheduleService(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public String getAllSessions() {
        StringBuilder sb = new StringBuilder("SCHEDULE:");
        String sql = "SELECT s.session_id, f.title, h.name, s.start_time, s.price " +
                "FROM sessions s " +
                "JOIN films f ON s.film_id = f.film_id " +
                "JOIN halls h ON s.hall_id = h.hall_id " +
                "WHERE s.start_time > NOW() " +
                "ORDER BY s.start_time";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                if (sb.length() > 9) sb.append(";");
                sb.append(rs.getInt("session_id")).append("|")
                        .append(rs.getString("title")).append("|")
                        .append(rs.getString("name")).append("|")
                        .append(rs.getTimestamp("start_time")).append("|")
                        .append(rs.getDouble("price"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "ERROR";
        }
        return sb.toString();
    }

    public String addSession(String filmName, String hallName, String startTime, String priceStr) {
        System.out.println("=== ScheduleService.addSession() ===");
        System.out.println("filmName: '" + filmName + "'");
        System.out.println("hallName: '" + hallName + "'");
        System.out.println("startTime: '" + startTime + "'");
        System.out.println("priceStr: '" + priceStr + "'");

        // Получаем film_id
        int filmId = getFilmIdByName(filmName);
        System.out.println("filmId: " + filmId);
        if (filmId == -1) {
            return "FILM_NOT_FOUND";
        }

        // Получаем hall_id
        int hallId = getHallIdByName(hallName);
        System.out.println("hallId: " + hallId);
        if (hallId == -1) {
            return "HALL_NOT_FOUND";
        }

        // Парсинг цены
        double price;
        try {
            String normalizedPrice = priceStr.replace(',', '.');
            System.out.println("normalizedPrice: '" + normalizedPrice + "'");
            price = Double.parseDouble(normalizedPrice);
            System.out.println("price (double): " + price);
        } catch (NumberFormatException e) {
            System.out.println("ОШИБКА парсинга цены: " + e.getMessage());
            return "INVALID_PRICE";
        }

        if (price <= 0) {
            return "INVALID_PRICE";
        }

        // Проверка конфликта
        if (isConflict(hallId, startTime)) {
            System.out.println("Конфликт расписания!");
            return "CONFLICT";
        }

        // Вставка в БД
        String sql = "INSERT INTO sessions (film_id, hall_id, start_time, price) VALUES (?, ?, ?, ?)";
        System.out.println("SQL: " + sql);

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, filmId);
            pstmt.setInt(2, hallId);
            pstmt.setTimestamp(3, Timestamp.valueOf(startTime));
            pstmt.setDouble(4, price);
            pstmt.executeUpdate();

            System.out.println("Сеанс успешно добавлен!");
            return "SESSION_ADDED";

        } catch (SQLException e) {
            System.out.println("SQL Ошибка: " + e.getMessage());
            e.printStackTrace();
            return "ERROR: " + e.getMessage();
        }
    }

    private int getFilmIdByName(String title) {
        String sql = "SELECT film_id FROM films WHERE title = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, title);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt("film_id");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    private int getHallIdByName(String name) {
        String sql = "SELECT hall_id FROM halls WHERE name = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt("hall_id");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    private boolean isConflict(int hallId, String startTime) {
        String sql = "SELECT 1 FROM sessions WHERE hall_id = ? AND start_time = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, hallId);
            pstmt.setTimestamp(2, Timestamp.valueOf(startTime));
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    public String deleteSession(int sessionId) {
        String sql = "DELETE FROM sessions WHERE session_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, sessionId);
            pstmt.executeUpdate();
            return "DELETED";
        } catch (SQLException e) {
            e.printStackTrace();
            return "ERROR";
        }
    }

    public String getAllSessionsFull() {
        StringBuilder sb = new StringBuilder("SCHEDULE:");
        String sql = "SELECT s.session_id, f.title, h.name, s.start_time, s.price " +
                "FROM sessions s " +
                "JOIN films f ON s.film_id = f.film_id " +
                "JOIN halls h ON s.hall_id = h.hall_id " +
                "ORDER BY s.start_time";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                if (sb.length() > 9) sb.append(";");
                sb.append(rs.getInt("session_id")).append("|")
                        .append(rs.getString("title")).append("|")
                        .append(rs.getString("name")).append("|")
                        .append(rs.getTimestamp("start_time")).append("|")
                        .append(rs.getDouble("price"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "ERROR";
        }
        return sb.toString();
    }
}