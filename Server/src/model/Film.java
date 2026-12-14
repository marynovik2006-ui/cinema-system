package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Film implements Serializable {
    private int id;
    private String title;
    private String description;
    private String genre;
    private int duration;
    private String ageRating;

    public Film(int id, String title, String description, String genre, int duration, String ageRating) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.genre = genre;
        this.duration = duration;
        this.ageRating = ageRating;
    }


    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getGenre() { return genre; }
    public int getDuration() { return duration; }
    public String getAgeRating() { return ageRating; }


    @Override
    public String toString() {
        return id + "|" + title + "|" + genre + "|" + duration + "|" + ageRating;
    }

    public static Film fromString(String str) {
        String[] parts = str.split("\\|");
        return new Film(
                Integer.parseInt(parts[0]),
                parts[1],
                "",  // description можно передать отдельно
                parts[2],
                Integer.parseInt(parts[3]),
                parts[4]
        );
    }
    public static List<Film> parseFilmList(String data) {
        List<Film> films = new ArrayList<>();
        if (data == null || data.isEmpty()) return films;

        String[] filmStrings = data.split(";");
        for (String filmStr : filmStrings) {
            String[] parts = filmStr.split("\\|");
            if (parts.length >= 5) {
                films.add(new Film(
                        Integer.parseInt(parts[0]),
                        parts[1],
                        parts.length > 5 ? parts[5] : "",
                        parts[2],
                        Integer.parseInt(parts[3]),
                        parts[4]
                ));
            }
        }
        return films;
    }
}