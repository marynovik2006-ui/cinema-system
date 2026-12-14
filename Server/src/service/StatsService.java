package service;

import db.DatabaseManager;
import java.sql.*;

public class StatsService {
    private final DatabaseManager dbManager;

    public StatsService(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public String getStats() {
        StringBuilder sb = new StringBuilder("STATS:");

        try {

            String filmsSql = "SELECT COUNT(*) as count FROM films";
            try (Connection conn = dbManager.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(filmsSql);
                 ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    sb.append("| СТАТИСТИКА КИНОТЕАТРА ");
                    sb.append("|━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
                    sb.append("|Всего фильмов в прокате: ").append(rs.getInt("count"));
                    sb.append("|");
                }
            }

            // Статистика по бронированиям
            String bookingsSql = "SELECT COUNT(*) as total, COALESCE(SUM(s.price), 0) as sum " +
                    "FROM bookings b " +
                    "JOIN sessions s ON b.session_id = s.session_id " +
                    "WHERE b.status = 'active'";

            try (Connection conn = dbManager.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(bookingsSql);
                 ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int total = rs.getInt("total");
                    double sum = rs.getDouble("sum");
                    sb.append(" Забронировано билетов: ").append(total).append(" шт.");
                    sb.append("| Ожидаемая выручка: ").append(String.format("%.2f", sum)).append(" BYN");
                    sb.append("|");
                }
            }

            // Рейтинг фильмов
            sb.append(" РЕЙТИНГ ФИЛЬМОВ ПО ПОПУЛЯРНОСТИ ");
            sb.append("|━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

            String ratingSql = "SELECT f.title, COUNT(b.booking_id) as cnt " +
                    "FROM films f " +
                    "LEFT JOIN sessions s ON f.film_id = s.film_id " +
                    "LEFT JOIN bookings b ON s.session_id = b.session_id " +
                    "    AND b.status = 'active' " +
                    "    AND b.booking_time > DATE_SUB(NOW(), INTERVAL 30 DAY) " +
                    "GROUP BY f.film_id, f.title " +
                    "ORDER BY cnt DESC";

            try (Connection conn = dbManager.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(ratingSql);
                 ResultSet rs = pstmt.executeQuery()) {

                int rank = 1;
                boolean hasData = false;
                while (rs.next()) {
                    hasData = true;
                    String title = rs.getString("title");
                    int cnt = rs.getInt("cnt");
                    sb.append("|").append(rank++).append(". ").append(title).append(" — ").append(cnt).append(" броней");
                }
                if (!hasData) {
                    sb.append("|   Нет данных о бронированиях");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            sb.append("| Ошибка загрузки статистики: ").append(e.getMessage());
        }

        String result = sb.toString();
        System.out.println("StatsService возвращает: " + result);
        return result;
    }
}