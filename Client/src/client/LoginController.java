package client;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class LoginController extends AbstractController {

    private static String currentUsername = null;
    private static int currentUserId = -1;

    public static String getCurrentUsername() {    // Статический геттер
        return currentUsername;
    }

    public static void setCurrentUsername(String username) {  // Статический сеттер
        currentUsername = username;
    }
    public static int getCurrentUserId() {
        return currentUserId;
    }

    public static void setCurrentUserId(int userId) {
        currentUserId = userId;
    }


    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @Override
    public void initialize() {
        // Инициализация, если нужна
        showInfo(errorLabel, "Введите логин и пароль");
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError(errorLabel, "Введите логин и пароль");
            return;
        }

        showInfo(errorLabel, "Подключение к серверу...");

        String response = UserSender.sendCommand("LOGIN:" + username + ":" + password);

        if ("LOGIN_OK".equals(response)) {
            currentUsername = username;
            setCurrentUsername(username);


            String userIdResponse = UserSender.sendCommand("GET_USER_ID:" + username);
            try {
                currentUserId = Integer.parseInt(userIdResponse);
                setCurrentUserId(currentUserId);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка получения ID пользователя");
            }

            String role = UserSender.sendCommand("GET_ROLE:" + username);

            if ("ADMIN".equals(role)) {
                showSuccess(errorLabel, "Вход выполнен! Загрузка админ-панели...");
                openAdminWindow();
            } else if ("MANAGER".equals(role)) {
                showSuccess(errorLabel, "Вход выполнен! Загрузка панели менеджера...");
                openManagerWindow();
            } else {
                showSuccess(errorLabel, "Вход выполнен! Загрузка афиши...");
                openMainWindow();
            }
        } else if ("USER_BLOCKED".equals(response)) {
            showError(errorLabel, "Ваш аккаунт был заблокирован");
        } else if ("LOGIN_FAILED".equals(response)) {
            showError(errorLabel, "Неверный логин или пароль");
        }
        else if ("LOGIN_FAILED".equals(response)) {
            showError(errorLabel, "Неверный логин или пароль");
        } else {
            showError(errorLabel, "Ошибка: " + response);
        }
    }

    @FXML
    private void handleRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/register.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root, 450, 600));
            stage.setTitle("Регистрация");
            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
            showError(errorLabel, "Ошибка открытия формы регистрации: " + e.getMessage());
        }
    }

    private void openMainWindow() {
        try {
            System.out.println("=== ОТКРЫТИЕ ГЛАВНОГО ОКНА ===");
            System.out.println("currentUsername: " + currentUsername);
            System.out.println("currentUserId: " + currentUserId);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/catalog.fxml"));
            Parent root = loader.load();

            CatalogController controller = loader.getController();
            controller.setUsername(currentUsername, currentUserId);

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root, 1100, 750));
            stage.setTitle("Кинотеатр - Личный кабинет");

        } catch (Exception e) {
            e.printStackTrace();
            showError(errorLabel, "Ошибка");
        }
    }

    private void openAdminWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/admin.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root, 1100, 750));
            stage.setTitle("Кинотеатр - Панель администратора");
        } catch (Exception e) {
            e.printStackTrace();
            showError(errorLabel, "Ошибка открытия админ-панели: " + e.getMessage());
        }
    }

    private void openManagerWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/manager.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root, 1100, 700));
            stage.setTitle("Кинотеатр - Панель менеджера");
        } catch (Exception e) {
            e.printStackTrace();
            showError(errorLabel, "Ошибка открытия панели менеджера: " + e.getMessage());
        }
    }
}