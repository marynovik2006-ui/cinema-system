package client;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class BookingController extends AbstractController {

    @FXML private Label filmLabel;
    @FXML private Label sessionLabel;
    @FXML private Label seatsLabel;
    @FXML private Label totalPriceLabel;
    @FXML private Label statusLabel;

    private int sessionId;
    private String seats;
    private double totalPrice;
    private boolean confirmed = false;

    @Override
    public void initialize() {
        // Инициализация
    }
    public boolean isConfirmed() {
        return confirmed;
    }
    public void setBookingData(String filmName, String sessionTime, String seats, double price, int sessionId) {
        filmLabel.setText(filmName);
        sessionLabel.setText(sessionTime);
        seatsLabel.setText(seats);
        totalPriceLabel.setText(price + " BYN");
        this.seats = seats;
        this.totalPrice = price;
        this.sessionId = sessionId;
    }

    @FXML
    private void confirmBooking() {
        showInfo(statusLabel, "Бронирование...");
        confirmed = true;  // ← УСТАНАВЛИВАЕМ ФЛАГ

        // Закрываем окно
        Stage stage = (Stage) statusLabel.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void cancelBooking() {
        confirmed = false;
        Stage stage = (Stage) statusLabel.getScene().getWindow();
        stage.close();
    }
}
