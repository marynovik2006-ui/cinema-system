package service;

import db.DatabaseManager;
import java.sql.*;

public class BookingService {
    private final DatabaseManager dbManager;

    public BookingService(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public String createBooking(int sessionId, int userId, String seats, double totalPrice) {
        System.out.println("=== BookingService.createBooking ===");
        System.out.println("sessionId: " + sessionId);
        System.out.println("userId: " + userId);
        System.out.println("seats: " + seats);
        System.out.println("totalPrice: " + totalPrice);

        // Проверка существования пользователя
        String checkUserSql = "SELECT user_id, username FROM users WHERE user_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(checkUserSql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (!rs.next()) {
                System.out.println(" Пользователь с ID " + userId + " НЕ СУЩЕСТВУЕТ!");
                return "USER_NOT_FOUND";
            } else {
                System.out.println(" Пользователь найден: " + rs.getString("username"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return "ERROR_CHECKING_USER";
        }

        String[] seatArray = seats.split(";");

        // Проверяем все места на занятость
        String checkSeatSql = "SELECT 1 FROM bookings WHERE session_id = ? AND seat_row = ? AND seat_number = ? AND status = 'active'";

        for (String seat : seatArray) {
            String[] parts = seat.split(",");
            int row = Integer.parseInt(parts[0]);
            int seatNum = Integer.parseInt(parts[1]);

            try (Connection conn = dbManager.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(checkSeatSql)) {
                pstmt.setInt(1, sessionId);
                pstmt.setInt(2, row);
                pstmt.setInt(3, seatNum);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    System.out.println(" Место " + row + "," + seatNum + " уже занято!");
                    return "SEAT_TAKEN";
                }
            } catch (SQLException e) {
                e.printStackTrace();
                return "ERROR_CHECKING_SEAT";
            }
        }


        String sql = "INSERT INTO bookings (session_id, user_id, seat_row, seat_number, status) VALUES (?, ?, ?, ?, 'active')";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (String seat : seatArray) {
                String[] parts = seat.split(",");
                int row = Integer.parseInt(parts[0]);
                int seatNum = Integer.parseInt(parts[1]);

                pstmt.setInt(1, sessionId);
                pstmt.setInt(2, userId);
                pstmt.setInt(3, row);
                pstmt.setInt(4, seatNum);
                pstmt.addBatch();
            }

            pstmt.executeBatch();
            System.out.println(" Бронирование успешно создано!");
            return "BOOKING_OK";

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println(" Ошибка при бронировании: " + e.getMessage());
            return "ERROR: " + e.getMessage();
        }
    }
    public String getAllBookings() {
        StringBuilder sb = new StringBuilder("BOOKINGS:");
        String sql = "SELECT b.booking_id, u.username, f.title, h.name, s.start_time, " +
                "b.seat_row, b.seat_number, b.status " +
                "FROM bookings b " +
                "JOIN users u ON b.user_id = u.user_id " +
                "JOIN sessions s ON b.session_id = s.session_id " +
                "JOIN films f ON s.film_id = f.film_id " +
                "JOIN halls h ON s.hall_id = h.hall_id " +
                "ORDER BY s.start_time";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                if (sb.length() > 9) sb.append(";");
                sb.append(rs.getInt("booking_id")).append("|")
                        .append(rs.getString("username")).append("|")
                        .append(rs.getString("title")).append("|")
                        .append(rs.getString("name")).append("|")
                        .append(rs.getTimestamp("start_time")).append("|")
                        .append("Ряд " + rs.getInt("seat_row") + ", Место " + rs.getInt("seat_number")).append("|")
                        .append(rs.getString("status"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "ERROR";
        }
        return sb.toString();
    }
    public String getSeatsMap(int sessionId) {
        StringBuilder sb = new StringBuilder("SEATS_MAP:");


        String hallSql = "SELECT h.rows_count, h.seats_per_row " +
                "FROM sessions s " +
                "JOIN halls h ON s.hall_id = h.hall_id " +
                "WHERE s.session_id = ?";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(hallSql)) {

            pstmt.setInt(1, sessionId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int rows = rs.getInt("rows_count");
                int seats = rs.getInt("seats_per_row");
                sb.append(rows).append("|").append(seats).append("|");
            } else {
                return "SEATS_MAP:0|0|";
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return "SEATS_MAP:0|0|";
        }

        // Получаем занятые места
        String takenSql = "SELECT seat_row, seat_number FROM bookings " +
                "WHERE session_id = ? AND status = 'active'";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(takenSql)) {

            pstmt.setInt(1, sessionId);
            ResultSet rs = pstmt.executeQuery();

            boolean first = true;
            while (rs.next()) {
                if (!first) sb.append(";");
                sb.append(rs.getInt("seat_row")).append(",").append(rs.getInt("seat_number"));
                first = false;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        System.out.println("getSeatsMap возвращает: " + sb.toString());
        return sb.toString();
    }
}