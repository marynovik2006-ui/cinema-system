package client;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Film;
import java.util.ArrayList;
import java.util.HashSet;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Pos;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import java.util.List;
import java.util.Set;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.HBox;

public class CatalogController extends AbstractController {


    @FXML
    private ListView<String> filmsListView;
    @FXML
    private TextArea filmDetailsArea;
    @FXML
    private ComboBox<SessionInfo> sessionComboBox;
    @FXML
    private TextField rowField;
    @FXML
    private TextField seatField;
    @FXML
    private ListView<String> selectedSeatsList;
    @FXML
    private Label totalPriceLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private Label userNameLabel;
    // Вкладка "Мои билеты"
    @FXML
    private ListView<String> bookingsListView;
    @FXML
    private Label bookingsStatusLabel;
    @FXML
    private GridPane seatsGrid;



    @FXML
    private TextField editEmailField;
    @FXML
    private TextField editPhoneField;
    @FXML
    private PasswordField editPasswordField;
    @FXML
    private Label profileStatusLabel;


    private List<Film> films;
    private List<SessionInfo> sessions = new ArrayList<>();
    private List<String> selectedSeats = new ArrayList<>();
    private int currentFilmId = -1;
    private int currentSessionId = -1;
    private double currentPrice = 0.0;
    private String currentUsername;
    private int currentUserId;
    private int currentHallId = -1;
    private int currentHallRows = 0;
    private int currentHallSeats = 0;
    private Set<String> takenSeats = new HashSet<>();


    private static class SessionInfo {
        private final int id;
        private final int hallId;
        private final String hall;
        private final String time;
        private final double price;

        public SessionInfo(int id, int hallId, String hall, String time, double price) {
            this.id = id;
            this.hallId = hallId;
            this.hall = hall;
            this.time = time;
            this.price = price;
        }

        public int getId() { return id; }
        public int getHallId() { return hallId; }
        public double getPrice() { return price; }

        @Override
        public String toString() {
            return hall + " | " + time + " | " + price + " BYN";
        }
    }


    public void setUsername(String username, int userId) {
        System.out.println("=== CatalogController.setUsername ===");
        System.out.println("Получен username: " + username);
        System.out.println("Получен userId: " + userId);

        this.currentUsername = username;
        this.currentUserId = userId;
        if (userNameLabel != null) {
            userNameLabel.setText("👤 " + username);
        }
        loadMyBookings();
        loadUserProfile();
    }


    @FXML
    private void loadMyBookings() {
        if (bookingsStatusLabel == null) return;

        showInfo(bookingsStatusLabel, "Загрузка ваших билетов...");
        String response = UserSender.sendCommand("GET_MY_BOOKINGS:" + currentUserId);

        bookingsListView.getItems().clear();

        if (response != null && response.startsWith("BOOKINGS:")) {
            String data = response.substring(9);
            String[] bookings = data.split(";");

            for (String booking : bookings) {
                if (!booking.isEmpty()) {
                    bookingsListView.getItems().add(booking);
                }
            }
            showSuccess(bookingsStatusLabel, "У вас " + bookingsListView.getItems().size() + " активных бронирований");
        } else if ("NO_BOOKINGS".equals(response)) {
            showInfo(bookingsStatusLabel, "У вас пока нет бронирований");
        } else {
            showError(bookingsStatusLabel, "Ошибка: " + response);
        }
    }

    @FXML
    private void cancelBooking() {
        String selected = bookingsListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning(bookingsStatusLabel, "Выберите билет для отмены");
            return;
        }

        String[] parts = selected.split("\\|");
        if (parts.length >= 1) {
            int bookingId = Integer.parseInt(parts[0]);

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Подтверждение отмены");
            alert.setHeaderText("Вы уверены, что хотите отменить бронирование?");
            alert.setContentText(selected);

            if (alert.showAndWait().get() == ButtonType.OK) {
                // ← передаём userId
                String response = UserSender.sendCommand("CANCEL_BOOKING:" + bookingId + ":" + currentUserId);

                if ("CANCELLED".equals(response)) {
                    showSuccess(bookingsStatusLabel, "Бронирование отменено");
                    loadMyBookings();
                } else if ("TOO_LATE".equals(response)) {
                    showError(bookingsStatusLabel, "Отмена невозможна: до сеанса осталось менее 2 часов");
                } else {
                    showError(bookingsStatusLabel, "Ошибка: " + response);
                }
            }
        }
    }


    @FXML
    private void loadUserProfile() {
        String response = UserSender.sendCommand("GET_USER_PROFILE:" + currentUserId);

        if (response != null && response.startsWith("PROFILE:")) {
            String data = response.substring(8);
            String[] parts = data.split("\\|");
            if (parts.length >= 3) {
                // Логин больше не устанавливаем
                editEmailField.setText(parts[1]);   // email
                editPhoneField.setText(parts[2]);   // phone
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

        showInfo(profileStatusLabel, "Сохранение изменений...");

        String response = UserSender.sendCommand("UPDATE_PROFILE:" + currentUserId + ":" + email + ":" + phone + ":" + newPassword);

        if ("UPDATED".equals(response)) {
            showSuccess(profileStatusLabel, "Данные успешно обновлены!");
            editPasswordField.clear();
        } else {
            showError(profileStatusLabel, "Ошибка: " + response);
        }
    }

    @Override
    public void initialize() {
        if (userNameLabel != null && currentUsername != null) {
            userNameLabel.setText("👤 " + currentUsername);
        }

        showInfo(statusLabel, "Загрузка афиши...");
        loadFilms();


        filmsListView.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                int index = filmsListView.getSelectionModel().getSelectedIndex();
                if (index >= 0 && index < films.size()) {
                    showFilmDetails(films.get(index));
                }
            }
        });


        sessionComboBox.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                loadSessionPrice(selected);
            }
        });
    }

    private void loadFilms() {
        String response = UserSender.sendCommand("GET_FILMS");

        if (response != null && response.startsWith("FILMS:")) {
            filmsListView.getItems().clear();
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
                        filmsListView.getItems().add( film.getTitle() + "  |  " + film.getGenre());
                    }
                }
            }
            showSuccess(statusLabel, "Загружено фильмов: " + films.size());
        } else {
            showError(statusLabel, "Ошибка загрузки: " + response);
        }
    }

    private void showFilmDetails(Film film) {
        currentFilmId = film.getId();

        filmDetailsArea.setText(

                         film.getTitle() + "\n" +

                        "   Жанр: " + film.getGenre() + "\n" +
                        "   Длительность: " + film.getDuration() + " минут\n" +
                        "   Возрастной рейтинг: " + film.getAgeRating() + "\n" +

                        "   Описание:\n  " + film.getDescription() + "\n"

        );

        loadSessions(film.getId());
    }

    private void loadSessions(int filmId) {
        showInfo(statusLabel, "Загрузка сеансов...");
        String response = UserSender.sendCommand("GET_SESSIONS:" + filmId);

        System.out.println("GET_SESSIONS ответ: " + response);

        sessionComboBox.getItems().clear();
        sessions.clear();

        if (response != null && response.startsWith("SESSIONS:")) {
            String data = response.substring(9);
            String[] sessionData = data.split(";");

            for (String session : sessionData) {
                if (!session.isEmpty()) {
                    String[] parts = session.split("\\|");
                    System.out.println("Сеанс части: " + parts.length);
                    for (int i = 0; i < parts.length; i++) {
                        System.out.println("  parts[" + i + "] = " + parts[i]);
                    }

                    // Формат: sessionId|hallId|hallName|startTime|price
                    if (parts.length >= 5) {
                        try {
                            int id = Integer.parseInt(parts[0]);
                            int hallId = Integer.parseInt(parts[1]);
                            String hall = parts[2];
                            String time = parts[3];
                            double price = Double.parseDouble(parts[4]);

                            SessionInfo info = new SessionInfo(id, hallId, hall, time, price);
                            sessions.add(info);
                            sessionComboBox.getItems().add(info);
                        } catch (NumberFormatException e) {
                            System.out.println("Ошибка парсинга: " + e.getMessage());
                        }
                    }
                }
            }
            showInfo(statusLabel, "Доступно сеансов: " + sessions.size());
        } else {
            showInfo(statusLabel, "Нет доступных сеансов");
        }
    }
    @FXML
    private void addSeat() {
        String row = rowField.getText().trim();
        String seat = seatField.getText().trim();

        if (row.isEmpty() || seat.isEmpty()) {
            showWarning(statusLabel, "Введите ряд и место");
            return;
        }

        if (currentSessionId == -1) {
            showWarning(statusLabel, "Сначала выберите сеанс");
            return;
        }

        String seatKey = "Ряд " + row + ", Место " + seat;

        if (selectedSeats.contains(seatKey)) {
            showWarning(statusLabel, "Это место уже добавлено");
            return;
        }

        selectedSeats.add(seatKey);
        selectedSeatsList.getItems().add(seatKey);
        rowField.clear();
        seatField.clear();
        updateTotalPrice();
        showInfo(statusLabel, "Место добавлено");
    }

    @FXML
    private void removeSelectedSeat() {
        int index = selectedSeatsList.getSelectionModel().getSelectedIndex();
        if (index >= 0) {
            selectedSeats.remove(index);
            selectedSeatsList.getItems().remove(index);
            updateTotalPrice();
            showInfo(statusLabel, "Место удалено");
        } else {
            showWarning(statusLabel, "Выберите место для удаления");
        }
    }

    private void updateTotalPrice() {
        double total = selectedSeats.size() * currentPrice;
        totalPriceLabel.setText(String.format("%.2f BYN", total));
    }

    @FXML
    private void handleBooking() {
        if (currentSessionId == -1) {
            showWarning(statusLabel, "Выберите сеанс");
            return;
        }

        if (selectedSeats.isEmpty()) {
            showWarning(statusLabel, "Выберите места");
            return;
        }

        StringBuilder seatsBuilder = new StringBuilder();
        for (String seat : selectedSeats) {
            String[] parts = seat.replace("Ряд ", "").replace("Место ", "").split(", ");
            if (seatsBuilder.length() > 0) seatsBuilder.append(";");
            seatsBuilder.append(parts[0]).append(",").append(parts[1]);
        }
        String seatsStr = seatsBuilder.toString();
        double totalPrice = selectedSeats.size() * currentPrice;

        showConfirmationDialog(seatsStr, totalPrice);
    }

    private void showConfirmationDialog(String seats, double totalPrice) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/booking.fxml"));
            Parent root = loader.load();

            BookingController controller = loader.getController();

            String filmName = films.get(filmsListView.getSelectionModel().getSelectedIndex()).getTitle();
            String sessionTime = sessionComboBox.getValue().toString();

            controller.setBookingData(filmName, sessionTime, seats, totalPrice, currentSessionId);

            Stage stage = new Stage();
            stage.setTitle("Подтверждение бронирования");
            stage.setScene(new Scene(root, 550, 500));
            stage.initModality(Modality.APPLICATION_MODAL);


            stage.showAndWait();


            if (controller.isConfirmed()) {
                String response = UserSender.sendCommand("BOOKING:" + currentSessionId + ":" + seats + ":" + totalPrice + ":" + currentUserId);
                System.out.println("Ответ на BOOKING: " + response);

                if ("BOOKING_OK".equals(response)) {
                    selectedSeats.clear();
                    selectedSeatsList.getItems().clear();
                    updateTotalPrice();
                    showInfo(statusLabel, "Бронирование выполнено!");
                    loadMyBookings();
                } else if ("USER_NOT_FOUND".equals(response)) {
                    showError(statusLabel, "Ошибка: пользователь не найден");
                } else if ("SEAT_TAKEN".equals(response)) {
                    showError(statusLabel, "Ошибка: некоторые места уже заняты");
                } else {
                    showError(statusLabel, "Ошибка: " + response);
                }
            } else {
                showInfo(statusLabel, "Бронирование отменено");
            }

        } catch (Exception e) {
            e.printStackTrace();
            showError(statusLabel, "Ошибка открытия окна бронирования: " + e.getMessage());
        }
    }

    private void loadSessionPrice(SessionInfo selectedSession) {
        if (selectedSession != null) {
            currentSessionId = selectedSession.getId();
            currentPrice = selectedSession.getPrice();
            currentHallId = selectedSession.getHallId();
            updateTotalPrice();

            System.out.println("=== loadSessionPrice ===");
            System.out.println("Выбран сеанс: id=" + currentSessionId);
            System.out.println("hallId=" + currentHallId);

            // ВАЖНО: Загружаем схему мест
            loadSeatsMap();
        }
    }

    private void loadSeatsMap() {
        System.out.println("=== loadSeatsMap ===");
        System.out.println("currentSessionId = " + currentSessionId);
        System.out.println("=== loadSeatsMap ВЫЗВАН ===");
        System.out.println("currentSessionId = " + currentSessionId);

        if (currentSessionId == -1) {
            System.out.println("sessionId = -1, выходим");
            return;
        }

        showInfo(statusLabel, "Загрузка схемы зала...");
        String response = UserSender.sendCommand("GET_SEATS_MAP:" + currentSessionId);

        System.out.println("GET_SEATS_MAP ответ: " + response);

        if (currentSessionId == -1) {
            System.out.println("sessionId = -1, выходим");
            return;
        }

        showInfo(statusLabel, "Загрузка схемы зала...");


        System.out.println("GET_SEATS_MAP ответ: " + response);

        if (response != null && response.startsWith("SEATS_MAP:")) {
            String data = response.substring(10);
            System.out.println("Данные после SEATS_MAP: " + data);

            String[] parts = data.split("\\|");
            System.out.println("Количество частей: " + parts.length);

            for (int i = 0; i < parts.length; i++) {
                System.out.println("parts[" + i + "] = " + parts[i]);
            }

            if (parts.length >= 2) {
                try {
                    currentHallRows = Integer.parseInt(parts[0]);
                    currentHallSeats = Integer.parseInt(parts[1]);
                    System.out.println("Рядов: " + currentHallRows + ", Мест: " + currentHallSeats);

                    takenSeats.clear();
                    if (parts.length >= 3 && !parts[2].isEmpty()) {
                        String[] taken = parts[2].split(";");
                        for (String seat : taken) {
                            if (!seat.isEmpty()) {
                                takenSeats.add(seat);
                                System.out.println("Занятое место: " + seat);
                            }
                        }
                    }

                    System.out.println("Вызываем drawSeatsMap()");
                    drawSeatsMap();
                } catch (NumberFormatException e) {
                    System.err.println("Ошибка парсинга: " + e.getMessage());
                }
            } else {
                System.out.println("Недостаточно данных в ответе");
            }
        } else {
            System.out.println("Ответ не начинается с SEATS_MAP или равен null");
            showError(statusLabel, "Ошибка загрузки схемы зала: " + response);
        }
    }

    // Отрисовка схемы мест
    private void drawSeatsMap() {
        System.out.println("=== drawSeatsMap ===");
        System.out.println("seatsGrid = " + seatsGrid);
        System.out.println("currentHallRows = " + currentHallRows);
        System.out.println("currentHallSeats = " + currentHallSeats);

        if (seatsGrid == null) {
            System.out.println("seatsGrid = null, выходим");
            return;
        }

        if (currentHallRows <= 0 || currentHallSeats <= 0) {
            System.out.println("Некорректные размеры зала");
            return;
        }


        seatsGrid.getChildren().clear();
        seatsGrid.setAlignment(Pos.CENTER);

        // Заголовок с номерами мест
        Label emptyCorner = new Label("");
        emptyCorner.setMinWidth(40);
        seatsGrid.add(emptyCorner, 0, 0);

        for (int seatNum = 1; seatNum <= currentHallSeats; seatNum++) {
            Label seatLabel = new Label(String.valueOf(seatNum));
            seatLabel.setMinWidth(35);
            seatLabel.setAlignment(Pos.CENTER);
            seatLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 11px;");
            seatsGrid.add(seatLabel, seatNum, 0);
        }


        for (int row = 1; row <= currentHallRows; row++) {
            // Номер ряда
            Label rowLabel = new Label(String.valueOf(row));
            rowLabel.setMinWidth(40);
            rowLabel.setAlignment(Pos.CENTER);
            rowLabel.setStyle("-fx-font-weight: bold; -fx-background-color: #34495e; -fx-text-fill: white; -fx-background-radius: 5;");
            seatsGrid.add(rowLabel, 0, row);


            for (int seatNum = 1; seatNum <= currentHallSeats; seatNum++) {
                String seatKey = row + "," + seatNum;
                boolean isTaken = takenSeats.contains(seatKey);
                boolean isSelected = selectedSeats.contains("Ряд " + row + ", Место " + seatNum);

                StackPane seatCell = new StackPane();
                seatCell.setMinWidth(35);
                seatCell.setMinHeight(35);
                seatCell.setMaxWidth(35);
                seatCell.setMaxHeight(35);

                Rectangle rect = new Rectangle(30, 30);
                rect.setArcWidth(5);
                rect.setArcHeight(5);

                if (isTaken) {
                    rect.setFill(Color.RED);
                    rect.setStroke(Color.DARKRED);
                } else if (isSelected) {
                    rect.setFill(Color.GREEN);
                    rect.setStroke(Color.DARKGREEN);
                } else {
                    rect.setFill(Color.LIGHTGRAY);
                    rect.setStroke(Color.GRAY);
                }

                Label seatLabel = new Label(String.valueOf(seatNum));
                seatLabel.setStyle("-fx-font-size: 10px;");

                seatCell.getChildren().addAll(rect, seatLabel);
                seatCell.setUserData(seatKey);

                // Обработчик клика по месту (только для свободных мест)
                if (!isTaken) {
                    final int r = row;
                    final int s = seatNum;
                    seatCell.setOnMouseClicked(event -> {
                        if (!isSelected) {
                            addSeatByClick(r, s);
                        } else {
                            showWarning(statusLabel, "Это место уже добавлено в корзину");
                        }
                    });
                } else {
                    Tooltip tooltip = new Tooltip("Место занято");
                    Tooltip.install(seatCell, tooltip);
                }

                seatsGrid.add(seatCell, seatNum, row);
            }
        }


        addLegend();
    }

    private void addLegend() {
        HBox legend = new HBox(15);
        legend.setAlignment(Pos.CENTER);
        legend.setStyle("-fx-padding: 10; -fx-background-color: #ecf0f1; -fx-background-radius: 5;");


        HBox freeBox = new HBox(5);
        Rectangle freeRect = new Rectangle(15, 15);
        freeRect.setFill(Color.LIGHTGRAY);
        freeRect.setStroke(Color.GRAY);
        Label freeLabel = new Label("Свободно");
        freeBox.getChildren().addAll(freeRect, freeLabel);


        HBox selectedBox = new HBox(5);
        Rectangle selectedRect = new Rectangle(15, 15);
        selectedRect.setFill(Color.GREEN);
        selectedRect.setStroke(Color.DARKGREEN);
        Label selectedLabel = new Label("Выбрано");
        selectedBox.getChildren().addAll(selectedRect, selectedLabel);


        HBox takenBox = new HBox(5);
        Rectangle takenRect = new Rectangle(15, 15);
        takenRect.setFill(Color.RED);
        takenRect.setStroke(Color.DARKRED);
        Label takenLabel = new Label("Занято");
        takenBox.getChildren().addAll(takenRect, takenLabel);

        legend.getChildren().addAll(freeBox, selectedBox, takenBox);


        if (!seatsGrid.getChildren().contains(legend)) {
            seatsGrid.add(legend, 0, currentHallRows + 1, currentHallSeats + 1, 1);
        }
    }

    @FXML
    private void addSeatByClick(int row, int seat) {
        String seatKey = "Ряд " + row + ", Место " + seat;

        if (selectedSeats.contains(seatKey)) {
            showWarning(statusLabel, "Это место уже добавлено");
            return;
        }

        selectedSeats.add(seatKey);
        selectedSeatsList.getItems().add(seatKey);
        updateTotalPrice();
        drawSeatsMap();
        showInfo(statusLabel, "Место " + row + "/" + seat + " добавлено");
    }




    @FXML
    private void handleExit() {
        System.exit(0);
    }
}