package service;

import db.DatabaseManager;
import java.sql.*;

public class AuthService {
    private final DatabaseManager dbManager;

    public AuthService(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }


    public String register(String username, String password, String email) {

        if (isUserExists(username, email)) {
            return "USER_EXISTS";
        }


        String hashedPassword = DatabaseManager.hashPassword(password);
        if (hashedPassword == null) {
            return "ERROR";
        }

        String sql = "INSERT INTO users (username, password_hash, email) VALUES (?, ?, ?)";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, username);
            pstmt.setString(2, hashedPassword);
            pstmt.setString(3, email);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {

                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int userId = generatedKeys.getInt(1);

                    assignUserRole(userId);
                }
                System.out.println(" Новый пользователь зарегистрирован: " + username);
                return "REGISTER_OK";
            } else {
                return "ERROR";
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return "ERROR";
        }
    }

    public String register(String username, String password, String email, String phone) {

        if (isUserExists(username, email)) {
            return "USER_EXISTS";
        }


        String hashedPassword = DatabaseManager.hashPassword(password);
        if (hashedPassword == null) {
            return "ERROR";
        }

        String sql = "INSERT INTO users (username, password_hash, email, phone) VALUES (?, ?, ?, ?)";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, username);
            pstmt.setString(2, hashedPassword);
            pstmt.setString(3, email);


            if (phone != null && !phone.isEmpty()) {
                pstmt.setString(4, phone);
            } else {
                pstmt.setNull(4, Types.VARCHAR);
            }

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int userId = generatedKeys.getInt(1);
                    assignUserRole(userId);
                }
                System.out.println(" Новый пользователь зарегистрирован: " + username);
                return "REGISTER_OK";
            } else {
                return "ERROR";
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return "ERROR";
        }
    }


    public String login(String username, String password) {
        String hashedPassword = DatabaseManager.hashPassword(password);
        if (hashedPassword == null) {
            return "ERROR";
        }


        String checkBlockSql = "SELECT is_blocked FROM users WHERE username = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(checkBlockSql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next() && rs.getBoolean("is_blocked")) {
                System.out.println(" Заблокированный пользователь пытался войти: " + username);
                return "USER_BLOCKED";
            }

        } catch (SQLException e) {
            e.printStackTrace();

        }


        String sql = "SELECT user_id, username, password_hash FROM users WHERE username = ?";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String storedHash = rs.getString("password_hash");
                if (storedHash.equals(hashedPassword)) {
                    System.out.println(" Пользователь вошёл: " + username);
                    return "LOGIN_OK";
                }
            }
            return "LOGIN_FAILED";

        } catch (SQLException e) {
            e.printStackTrace();
            return "ERROR";
        }
    }


    public String getUserRole(String username) {
        String sql = "SELECT r.role_name FROM users u " +
                "JOIN user_roles ur ON u.user_id = ur.user_id " +
                "JOIN roles r ON ur.role_id = r.role_id " +
                "WHERE u.username = ?";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("role_name");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "USER";
    }


    private boolean isUserExists(String username, String email) {
        String sql = "SELECT 1 FROM users WHERE username = ? OR email = ? LIMIT 1";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, email);
            ResultSet rs = pstmt.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            e.printStackTrace();
            return true;
        }
    }


    private void assignUserRole(int userId) {
        String sql = "INSERT INTO user_roles (user_id, role_id) VALUES (?, ?)";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // role_id = 3 для обычного пользователя (USER)
            pstmt.setInt(1, userId);
            pstmt.setInt(2, 3);  // USER role_id = 3
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public String getAllUsers() {
        StringBuilder sb = new StringBuilder("USERS:");
        String sql = "SELECT u.user_id, u.username, u.email, u.phone, r.role_name, u.is_blocked " +  // добавили is_blocked
                "FROM users u " +
                "LEFT JOIN user_roles ur ON u.user_id = ur.user_id " +
                "LEFT JOIN roles r ON ur.role_id = r.role_id";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                if (sb.length() > 6) sb.append(";");
                String status = rs.getBoolean("is_blocked") ? "Заблокирован" : "Активен";
                sb.append(rs.getInt("user_id")).append("|")
                        .append(rs.getString("username")).append("|")
                        .append(rs.getString("email")).append("|")
                        .append(rs.getString("phone") == null ? "" : rs.getString("phone")).append("|")
                        .append(rs.getString("role_name") == null ? "USER" : rs.getString("role_name")).append("|")
                        .append(status);  // добавили статус
            }
            return sb.toString();

        } catch (SQLException e) {
            e.printStackTrace();
            return "ERROR";
        }
    }


    public String assignRole(int userId, String roleName) {

        String getRoleIdSql = "SELECT role_id FROM roles WHERE role_name = ?";

        try (Connection conn = dbManager.getConnection()) {

            int roleId;
            try (PreparedStatement pstmt = conn.prepareStatement(getRoleIdSql)) {
                pstmt.setString(1, roleName);
                ResultSet rs = pstmt.executeQuery();
                if (!rs.next()) {
                    return "ROLE_NOT_FOUND";
                }
                roleId = rs.getInt("role_id");
            }


            String checkSql = "SELECT 1 FROM user_roles WHERE user_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(checkSql)) {
                pstmt.setInt(1, userId);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {

                    String updateSql = "UPDATE user_roles SET role_id = ? WHERE user_id = ?";
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                        updateStmt.setInt(1, roleId);
                        updateStmt.setInt(2, userId);
                        updateStmt.executeUpdate();
                    }
                } else {

                    String insertSql = "INSERT INTO user_roles (user_id, role_id) VALUES (?, ?)";
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                        insertStmt.setInt(1, userId);
                        insertStmt.setInt(2, roleId);
                        insertStmt.executeUpdate();
                    }
                }
            }

            return "ROLE_ASSIGNED";

        } catch (SQLException e) {
            e.printStackTrace();
            return "ERROR";
        }
    }
    public int getUserId(String username) {
        String sql = "SELECT user_id FROM users WHERE username = ?";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int userId = rs.getInt("user_id");
                System.out.println("🔍 getUserId(" + username + ") = " + userId);
                return userId;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("🔍 getUserId(" + username + ") = -1 (не найден)");
        return -1;
    }

    public String getUserProfile(int userId) {
        String sql = "SELECT email, phone FROM users WHERE user_id = ?";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return "PROFILE:" + "|" +
                        rs.getString("email") + "|" +
                        (rs.getString("phone") == null ? "" : rs.getString("phone"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "ERROR";
    }


    public String updateProfile(int userId, String email, String phone, String newPassword) {
        StringBuilder sql = new StringBuilder("UPDATE users SET email = ?, phone = ?");

        if (newPassword != null && !newPassword.isEmpty()) {
            sql.append(", password_hash = ?");
        }
        sql.append(" WHERE user_id = ?");

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            pstmt.setString(1, email);
            pstmt.setString(2, phone.isEmpty() ? null : phone);

            if (newPassword != null && !newPassword.isEmpty()) {
                if (newPassword.length() < 6) {
                    return "PASSWORD_TOO_SHORT";
                }
                pstmt.setString(3, DatabaseManager.hashPassword(newPassword));
                pstmt.setInt(4, userId);
            } else {
                pstmt.setInt(3, userId);
            }

            pstmt.executeUpdate();
            return "UPDATED";

        } catch (SQLException e) {
            e.printStackTrace();
            return "ERROR";
        }
    }


    public String getMyBookings(int userId) {
        StringBuilder sb = new StringBuilder("BOOKINGS:");
        String sql = "SELECT b.booking_id, f.title, h.name, s.start_time, b.seat_row, b.seat_number, b.status, s.price " +
                "FROM bookings b " +
                "JOIN sessions s ON b.session_id = s.session_id " +
                "JOIN films f ON s.film_id = f.film_id " +
                "JOIN halls h ON s.hall_id = h.hall_id " +
                "WHERE b.user_id = ? AND b.status = 'active' AND s.start_time > NOW() " +
                "ORDER BY s.start_time";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                if (sb.length() > 9) sb.append(";");
                sb.append(rs.getInt("booking_id")).append("|")
                        .append(rs.getString("title")).append("|")
                        .append(rs.getString("name")).append("|")
                        .append(rs.getTimestamp("start_time")).append("|")
                        .append("Ряд " + rs.getInt("seat_row") + ", Место " + rs.getInt("seat_number")).append("|")
                        .append(rs.getDouble("price")).append("|")
                        .append(rs.getString("status"));
            }

            if (sb.length() == 9) {
                return "NO_BOOKINGS";
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return "ERROR";
        }
        return sb.toString();
    }
    public String toggleBlockUser(int userId) {
        String sql = "UPDATE users SET is_blocked = NOT is_blocked WHERE user_id = ?";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.executeUpdate();


            String checkSql = "SELECT is_blocked FROM users WHERE user_id = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, userId);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next()) {
                return rs.getBoolean("is_blocked") ? "BLOCKED" : "UNBLOCKED";
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "ERROR";
    }


    public String cancelBooking(int bookingId, int userId) {
        String checkSql = "SELECT s.start_time FROM bookings b " +
                "JOIN sessions s ON b.session_id = s.session_id " +
                "WHERE b.booking_id = ? AND b.user_id = ? AND b.status = 'active'";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setInt(1, bookingId);
            checkStmt.setInt(2, userId);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                Timestamp startTime = rs.getTimestamp("start_time");
                Timestamp now = new Timestamp(System.currentTimeMillis());


                long hoursUntil = (startTime.getTime() - now.getTime()) / (1000 * 60 * 60);

                if (hoursUntil < 2) {
                    return "TOO_LATE";
                }
            } else {
                return "NOT_FOUND";
            }


            String updateSql = "UPDATE bookings SET status = 'cancelled' WHERE booking_id = ? AND user_id = ?";
            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setInt(1, bookingId);
                updateStmt.setInt(2, userId);
                updateStmt.executeUpdate();
                return "CANCELLED";
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return "ERROR";
        }
    }


}