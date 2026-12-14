package dao;

import db.DatabaseManager;
import model.Film;
import java.sql.*;
import java.util.*;

public class FilmDao {
    private final DatabaseManager db;

    public FilmDao(DatabaseManager db) {
        this.db = db;
    }

    public List<Film> getAllFilms() {
        List<Film> films = new ArrayList<>();
        String sql = "SELECT film_id, title, description, genre, duration, age_rating FROM films";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                films.add(new Film(
                        rs.getInt("film_id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("genre"),
                        rs.getInt("duration"),
                        rs.getString("age_rating")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return films;
    }

    public Film getFilmById(int id) {
        String sql = "SELECT film_id, title, description, genre, duration, age_rating FROM films WHERE film_id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Film(
                        rs.getInt("film_id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("genre"),
                        rs.getInt("duration"),
                        rs.getString("age_rating")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    public boolean addFilm(String title, String description, String genre, int duration, String ageRating) {
        String sql = "INSERT INTO films (title, description, genre, duration, age_rating) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = db.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, title);
            pstmt.setString(2, description);
            pstmt.setString(3, genre);
            pstmt.setInt(4, duration);
            pstmt.setString(5, ageRating);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean deleteFilm(int filmId) {
        String sql = "DELETE FROM films WHERE film_id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, filmId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
