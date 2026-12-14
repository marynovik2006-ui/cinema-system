package client;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class RegisterController extends AbstractController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField phoneField;

    @FXML
    private Label errorLabel;

    @Override
    public void initialize() {
        showInfo(errorLabel, "Заполните форму регистрации");
    }

    @FXML
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String email = emailField.getText().trim();
        String phone = phoneField != null ? phoneField.getText().trim() : "";

        if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
            showError(errorLabel, "Заполните все обязательные поля!");
            return;
        }

        if (password.length() < 6) {
            showError(errorLabel, "Пароль должен быть не менее 6 символов!");
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            showError(errorLabel, "Введите корректный email!");
            return;
        }

        showInfo(errorLabel, "Регистрация...");

        String response = UserSender.sendCommand("REGISTER:" + username + ":" + password + ":" + email + ":" + phone);

        if ("REGISTER_OK".equals(response)) {
            showSuccess(errorLabel, "Регистрация успешна!");
            goToLogin();
        } else if ("USER_EXISTS".equals(response)) {
            showError(errorLabel, "Данный логин уже занят!");
        } else {
            showError(errorLabel, "Ошибка: " + response);
        }
    }

    @FXML
    private void goToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root, 400, 550));
            stage.setTitle("Вход в систему");
            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
            showError(errorLabel, "Ошибка открытия формы входа: " + e.getMessage());
        }
    }
}