package dao;

import db.DatabaseManager;
import java.sql.*;

public class BookingDao {
    private final DatabaseManager db;

    public BookingDao(DatabaseManager db) {
        this.db = db;
    }

    public boolean isSeatTaken(int sessionId, int row, int seat) {
        String sql = "SELECT 1 FROM bookings WHERE session_id = ? AND seat_row = ? AND seat_number = ? AND status = 'active'";

        try (Connection conn = db.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, sessionId);
            pstmt.setInt(2, row);
            pstmt.setInt(3, seat);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return true;
        }
    }

    public boolean createBooking(int sessionId, int userId, int row, int seat) {
        String sql = "INSERT INTO bookings (session_id, user_id, seat_row, seat_number, status) VALUES (?, ?, ?, ?, 'active')";

        try (Connection conn = db.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, sessionId);
            pstmt.setInt(2, userId);
            pstmt.setInt(3, row);
            pstmt.setInt(4, seat);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
