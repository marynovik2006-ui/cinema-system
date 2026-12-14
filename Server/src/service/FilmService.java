package service;

import dao.FilmDao;
import dao.SessionDao;
import db.DatabaseManager;
import model.Film;
import java.util.List;

public class FilmService {
    private final FilmDao filmDao;
    private final SessionDao sessionDao;


    public FilmService(DatabaseManager db) {
        this.filmDao = new FilmDao(db);
        this.sessionDao = new SessionDao(db);
    }
    public String deleteFilm(int filmId) {
        boolean success = filmDao.deleteFilm(filmId);
        return success ? "DELETED" : "ERROR";
    }

    public String getAllFilms() {
        List<Film> films = filmDao.getAllFilms();
        StringBuilder sb = new StringBuilder("FILMS:");
        for (int i = 0; i < films.size(); i++) {
            if (i > 0) sb.append(";");
            Film f = films.get(i);
            // Формат: id|title|description|genre|duration|ageRating
            sb.append(f.getId()).append("|")
                    .append(f.getTitle()).append("|")
                    .append(f.getDescription()).append("|")
                    .append(f.getGenre()).append("|")
                    .append(f.getDuration()).append("|")
                    .append(f.getAgeRating());
        }
        return sb.toString();
    }
    public String addFilm(String title, String description, String genre, int duration, String ageRating) {
        boolean success = filmDao.addFilm(title, description, genre, duration, ageRating);
        if (success) {
            return "FILM_ADDED";
        } else {
            return "ERROR_ADDING_FILM";
        }
    }

    public String getSessionsByFilm(int filmId) {
        return sessionDao.getSessionsByFilm(filmId);
    }
}