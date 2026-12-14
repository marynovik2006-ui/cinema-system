package client;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.Film;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ManagerController extends AbstractController {


    @FXML private ListView<String> filmsListView;
    @FXML private TextField filmTitleField;
    @FXML private TextField filmGenreField;
    @FXML private TextField filmDurationField;
    @FXML private TextField filmAgeField;
    @FXML private TextArea filmDescField;
    @FXML private Label filmStatusLabel;
    private List<Film> films;


    @FXML private ComboBox<String> filmComboBox;
    @FXML private ComboBox<String> hallComboBox;
    @FXML private DatePicker datePicker;
    @FXML private TextField timeField;
    @FXML private TextField priceField;
    @FXML private ListView<String> scheduleListView;
    @FXML private Label scheduleStatusLabel;


    @FXML private ListView<String> allBookingsListView;
    @FXML private Label bookingsStatusLabel;


    @FXML private Label userNameLabel;
    @FXML private TextField editEmailField;
    @FXML private TextField editPhoneField;
    @FXML private PasswordField editPasswordField;
    @FXML private Label profileStatusLabel;

    private int currentUserId;
    private String currentUsername;

    public void setUserData(String username, int userId) {
        this.currentUsername = username;
        this.currentUserId = userId;
        if (userNameLabel != null) {
            userNameLabel.setText(username);
        }
        loadUserProfile();
        loadAllBookings();
    }

    @Override
    public void initialize() {
        if (filmComboBox != null) {
            filmComboBox.setItems(FXCollections.observableArrayList());
        }
        if (hallComboBox != null) {
            hallComboBox.setItems(FXCollections.observableArrayList());
        }

        loadFilms();
        loadHalls();
        loadSchedule();
    }


    @FXML
    private void loadFilms() {
        showInfo(filmStatusLabel, "Загрузка фильмов...");
        String response = UserSender.sendCommand("GET_FILMS");

        if (response != null && response.startsWith("FILMS:")) {
            filmsListView.getItems().clear();
            if (filmComboBox != null) filmComboBox.getItems().clear();

            String data = response.substring(6);
            String[] entries = data.split(";");

            films = new ArrayList<>();
            for (String entry : entries) {
                if (!entry.isEmpty()) {
                    String[] parts = entry.split("\\|");
                    if (parts.length >= 6) {
                        Film film = new Film(
                                Integer.parseInt(parts[0]),
                                parts[1],
                                parts[2],
                                parts[3],
                                Integer.parseInt(parts[4]),
                                parts[5]
                        );
                        films.add(film);
                        filmsListView.getItems().add("🎬 " + film.getTitle() + " (" + film.getGenre() + ") | " + film.getDuration() + " мин");
                        if (filmComboBox != null) {
                            filmComboBox.getItems().add(film.getTitle());
                        }
                    }
                }
            }
            showSuccess(filmStatusLabel, "Фильмов: " + films.size());
        } else {
            showError(filmStatusLabel, "Ошибка: " + response);
        }
    }

    @FXML
    private void addFilm() {
        String title = filmTitleField.getText().trim();
        String genre = filmGenreField.getText().trim();
        String durationStr = filmDurationField.getText().trim();
        String ageRating = filmAgeField.getText().trim();
        String description = filmDescField.getText().trim();

        if (title.isEmpty() || genre.isEmpty() || durationStr.isEmpty()) {
            showWarning(filmStatusLabel, "Заполните название, жанр и длительность");
            return;
        }

        int duration;
        try {
            duration = Integer.parseInt(durationStr);
        } catch (NumberFormatException e) {
            showError(filmStatusLabel, "Длительность должна быть числом");
            return;
        }

        String response = UserSender.sendCommand("ADD_FILM|" + title + "|" + description + "|" +
                genre + "|" + duration + "|" + ageRating);

        if ("FILM_ADDED".equals(response)) {
            showSuccess(filmStatusLabel, "Фильм добавлен!");
            filmTitleField.clear();
            filmGenreField.clear();
            filmDurationField.clear();
            filmAgeField.clear();
            filmDescField.clear();
            loadFilms();
        } else {
            showError(filmStatusLabel, "Ошибка: " + response);
        }
    }

    @FXML
    private void deleteFilm() {
        int selectedIndex = filmsListView.getSelectionModel().getSelectedIndex();
        if (selectedIndex < 0 || selectedIndex >= films.size()) {
            showWarning(filmStatusLabel, "Выберите фильм для удаления");
            return;
        }

        Film film = films.get(selectedIndex);

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение удаления");
        alert.setHeaderText("Удалить фильм \"" + film.getTitle() + "\"?");
        alert.setContentText("Все сеансы и бронирования этого фильма также будут удалены!");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String response = UserSender.sendCommand("DELETE_FILM:" + film.getId());
            if ("DELETED".equals(response)) {
                showSuccess(filmStatusLabel, "Фильм удалён!");
                loadFilms();
            } else {
                showError(filmStatusLabel, "Ошибка: " + response);
            }
        }
    }


    @FXML
    private void loadHalls() {
        String response = UserSender.sendCommand("GET_HALLS");
        if (response != null && response.startsWith("HALLS:")) {
            if (hallComboBox != null) {
                hallComboBox.getItems().clear();
                String data = response.substring(6);
                String[] halls = data.split(";");
                for (String hall : halls) {
                    if (!hall.isEmpty()) {
                        hallComboBox.getItems().add(hall);
                    }
                }
            }
        }
    }

    @FXML
    private void loadSchedule() {
        showInfo(scheduleStatusLabel, "Загрузка расписания...");
        String response = UserSender.sendCommand("GET_SCHEDULE_FULL");

        if (response != null && response.startsWith("SCHEDULE:")) {
            scheduleListView.getItems().clear();
            String data = response.substring(9);
            String[] sessions = data.split(";");
            for (String session : sessions) {
                if (!session.isEmpty()) {
                    scheduleListView.getItems().add(session);
                }
            }
            showSuccess(scheduleStatusLabel, "Сеансов: " + scheduleListView.getItems().size());
        } else {
            showError(scheduleStatusLabel, "Ошибка: " + response);
        }
    }

    @FXML
    private void addSession() {
        String film = filmComboBox.getValue();
        String hall = hallComboBox.getValue();
        String date = datePicker.getValue() != null ? datePicker.getValue().toString() : "";
        String time = timeField.getText();
        String price = priceField.getText();

        if (film == null || hall == null || date.isEmpty() || time.isEmpty() || price.isEmpty()) {
            showWarning(scheduleStatusLabel, "Заполните все поля");
            return;
        }

        if (!time.matches("([01]?[0-9]|2[0-3]):[0-5][0-9]")) {
            showError(scheduleStatusLabel, "Неверный формат времени (ЧЧ:ММ)");
            return;
        }

        double priceValue;
        try {
            priceValue = Double.parseDouble(price.replace(',', '.'));
        } catch (NumberFormatException e) {
            showError(scheduleStatusLabel, "Неверный формат цены");
            return;
        }

        String startTime = date + " " + time + ":00";
        String command = "ADD_SESSION|" + film + "|" + hall + "|" + startTime + "|" + priceValue;
        String response = UserSender.sendCommand(command);

        if ("SESSION_ADDED".equals(response)) {
            showSuccess(scheduleStatusLabel, "Сеанс добавлен!");
            timeField.clear();
            priceField.clear();
            loadSchedule();
        } else if ("CONFLICT".equals(response)) {
            showError(scheduleStatusLabel, "Данный зал уже занят под другой сеанс");
        } else {
            showError(scheduleStatusLabel, "Ошибка: " + response);
        }
    }

    @FXML
    private void deleteSession() {
        String selected = scheduleListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning(scheduleStatusLabel, "Выберите сеанс для удаления");
            return;
        }

        String[] parts = selected.split("\\|");
        int sessionId = Integer.parseInt(parts[0]);

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение удаления");
        alert.setHeaderText("Удалить сеанс?");
        alert.setContentText(selected);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String response = UserSender.sendCommand("DELETE_SESSION:" + sessionId);
            if ("DELETED".equals(response)) {
                showSuccess(scheduleStatusLabel, "Сеанс удалён!");
                loadSchedule();
            } else {
                showError(scheduleStatusLabel, "Ошибка: " + response);
            }
        }
    }


    @FXML
    private void loadAllBookings() {
        showInfo(bookingsStatusLabel, "Загрузка бронирований...");
        String response = UserSender.sendCommand("GET_ALL_BOOKINGS");

        if (response != null && response.startsWith("BOOKINGS:")) {
            allBookingsListView.getItems().clear();
            String data = response.substring(9);
            String[] bookings = data.split(";");
            for (String booking : bookings) {
                if (!booking.isEmpty()) {
                    allBookingsListView.getItems().add(booking);
                }
            }
            showSuccess(bookingsStatusLabel, "Бронирований: " + allBookingsListView.getItems().size());
        } else {
            showError(bookingsStatusLabel, "Ошибка: " + response);
        }
    }


    @FXML
    private void loadUserProfile() {
        String response = UserSender.sendCommand("GET_USER_PROFILE:" + currentUserId);

        if (response != null && response.startsWith("PROFILE:")) {
            String data = response.substring(8);
            String[] parts = data.split("\\|");
            if (parts.length >= 3) {
                editEmailField.setText(parts[1]);
                editPhoneField.setText(parts[2]);
            }
            showInfo(profileStatusLabel, "Данные загружены");
        } else {
            showError(profileStatusLabel, "Ошибка загрузки профиля");
        }
    }

    @FXML
    private void updateProfile() {
        String email = editEmailField.getText().trim();
        String phone = editPhoneField.getText().trim();
        String newPassword = editPasswordField.getText().trim();

        if (email.isEmpty()) {
            showWarning(profileStatusLabel, "Email не может быть пустым");
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            showWarning(profileStatusLabel, "Введите корректный email");
            return;
        }

        String response = UserSender.sendCommand("UPDATE_PROFILE:" + currentUserId + ":" + email + ":" + phone + ":" + newPassword);

        if ("UPDATED".equals(response)) {
            showSuccess(profileStatusLabel, "Данные обновлены!");
            editPasswordField.clear();
        } else if ("PASSWORD_TOO_SHORT".equals(response)) {
            showError(profileStatusLabel, "Пароль должен быть не менее 6 символов");
        } else {
            showError(profileStatusLabel, "Ошибка: " + response);
        }
    }

    @FXML
    private void handleExit() {
        System.exit(0);
    }
}