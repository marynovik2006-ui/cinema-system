package client;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.HashMap;
import java.util.Map;

public class AdminController extends AbstractController {


    @FXML private TableView<UserItem> usersTable;
    @FXML private TableColumn<UserItem, Integer> idColumn;
    @FXML private TableColumn<UserItem, String> usernameColumn;
    @FXML private TableColumn<UserItem, String> emailColumn;
    @FXML private TableColumn<UserItem, String> phoneColumn;
    @FXML private TableColumn<UserItem, String> roleColumn;
    @FXML private ComboBox<String> roleComboBox;
    @FXML private Label userStatusLabel;
    @FXML private TableColumn<UserItem, String> statusColumn;


    @FXML private ListView<String> hallsListView;
    @FXML private TextField hallNameField;
    @FXML private TextField hallRowsField;
    @FXML private TextField hallSeatsField;
    @FXML private ComboBox<String> hallTypeComboBox;
    @FXML private CheckBox hallBlockedCheckBox;
    @FXML private Label hallStatusLabel;


    @FXML private ComboBox<String> filmForPriceComboBox;
    @FXML private TextField basePriceField;
    @FXML private TextField vipPriceField;
    @FXML private TextField discountField;
    @FXML private Label priceStatusLabel;


    @FXML private TextArea statsArea;

    private ObservableList<UserItem> users = FXCollections.observableArrayList();
    private Map<String, Integer> hallIdMap = new HashMap<>();
    @Override
    public void initialize() {
        // Настройка таблицы пользователей
        idColumn.setCellValueFactory(cellData -> cellData.getValue().idProperty().asObject());
        usernameColumn.setCellValueFactory(cellData -> cellData.getValue().usernameProperty());
        emailColumn.setCellValueFactory(cellData -> cellData.getValue().emailProperty());
        phoneColumn.setCellValueFactory(cellData -> cellData.getValue().phoneProperty());
        roleColumn.setCellValueFactory(cellData -> cellData.getValue().roleProperty());
        statusColumn.setCellValueFactory(cellData -> cellData.getValue().statusProperty());

        roleComboBox.setItems(FXCollections.observableArrayList("USER", "MANAGER", "ADMIN"));

        // Настройка типов залов
        if (hallTypeComboBox != null) {
            hallTypeComboBox.setItems(FXCollections.observableArrayList("2D", "3D", "IMAX", "VIP"));
        }

        // Загрузка данных
        showInfo(userStatusLabel, "Загрузка данных...");
        loadUsers();
        loadHalls();
        loadFilmsForPrice();
        loadStats();
    }


    @FXML
    public void loadUsers() {
        showInfo(userStatusLabel, "Загрузка пользователей...");
        String response = UserSender.sendCommand("GET_ALL_USERS");

        if (response != null && response.startsWith("USERS:")) {
            users.clear();
            String data = response.substring(6);
            String[] entries = data.split(";");

            for (String entry : entries) {
                if (!entry.isEmpty()) {
                    String[] parts = entry.split("\\|");
                    if (parts.length >= 6) {
                        users.add(new UserItem(
                                Integer.parseInt(parts[0]),
                                parts[1],
                                parts[2],
                                parts[3],
                                parts[4],
                                parts[5]
                        ));
                    }
                }
            }
            usersTable.setItems(users);

        } else {
            showError(userStatusLabel, "Ошибка: " + response);
        }
    }

    @FXML
    private void assignRole() {
        UserItem selected = usersTable.getSelectionModel().getSelectedItem();
        String newRole = roleComboBox.getValue();

        if (selected == null) {
            showWarning(userStatusLabel, "Выберите пользователя");
            return;
        }
        if (newRole == null) {
            showWarning(userStatusLabel, "Выберите роль");
            return;
        }

        String response = UserSender.sendCommand("ASSIGN_ROLE:" + selected.getId() + ":" + newRole);

        if ("ROLE_ASSIGNED".equals(response)) {
            showSuccess(userStatusLabel, "Роль назначена!");
            loadUsers();
        } else {
            showError(userStatusLabel, "Ошибка: " + response);
        }
    }


    @FXML
    private void loadHalls() {
        if (hallStatusLabel == null) return;

        showInfo(hallStatusLabel, "Загрузка залов...");
        String response = UserSender.sendCommand("GET_HALLS_FULL");

        System.out.println("=== loadHalls() ===");
        System.out.println("Ответ сервера: " + response);

        if (response != null && response.startsWith("HALLS:")) {
            hallsListView.getItems().clear();
            hallIdMap.clear();

            String data = response.substring(6);
            String[] halls = data.split(";");

            for (String hall : halls) {
                if (!hall.isEmpty()) {
                    String[] parts = hall.split("\\|");
                    System.out.println("parts: " + java.util.Arrays.toString(parts));

                    if (parts.length >= 6) {
                        int hallId = Integer.parseInt(parts[0]);
                        String name = parts[1];
                        String type = parts[4];
                        String status = parts[5];

                        String displayText = name + " | " + type + " | " + status;
                        String keyForMap = name + " | " + type + " | " + status;

                        hallIdMap.put(keyForMap, hallId);
                        System.out.println("Добавлено в map: '" + keyForMap + "' -> " + hallId);

                        String icon = status.equals("Заблокирован") ? "🔴 " : "🟢 ";
                        hallsListView.getItems().add(icon + displayText);
                    }
                }
            }
            System.out.println("Карта hallIdMap: " + hallIdMap);
            showSuccess(hallStatusLabel, "Залов: " + hallsListView.getItems().size());
        } else {
            showError(hallStatusLabel, "Ошибка: " + response);
        }
    }
    @FXML
    private void addHall() {
        String name = hallNameField.getText().trim();
        String rowsStr = hallRowsField.getText().trim();
        String seatsStr = hallSeatsField.getText().trim();
        String type = hallTypeComboBox.getValue();
        boolean blocked = hallBlockedCheckBox.isSelected();

        if (name.isEmpty() || rowsStr.isEmpty() || seatsStr.isEmpty() || type == null) {
            showWarning(hallStatusLabel, "Заполните все поля");
            return;
        }

        int rows, seats;
        try {
            rows = Integer.parseInt(rowsStr);
            seats = Integer.parseInt(seatsStr);
        } catch (NumberFormatException e) {
            showError(hallStatusLabel, "Введите корректные числа");
            return;
        }

        // Формат команды: ADD_HALL:name:rows:seats:type:blocked
        String command = "ADD_HALL:" + name + ":" + rows + ":" + seats + ":" + type + ":" + blocked;
        System.out.println("Отправка команды: " + command);

        String response = UserSender.sendCommand(command);
        System.out.println("Ответ: " + response);

        if ("HALL_ADDED".equals(response)) {
            showSuccess(hallStatusLabel, "Зал добавлен!");
            hallNameField.clear();
            hallRowsField.clear();
            hallSeatsField.clear();
            loadHalls();
        } else {
            showError(hallStatusLabel, "Ошибка: " + response);
        }
    }

    @FXML
    private void toggleHallBlock() {
        if (hallStatusLabel == null) return;

        String selected = hallsListView.getSelectionModel().getSelectedItem();
        System.out.println("=== toggleHallBlock() ===");
        System.out.println("Выбрано: '" + selected + "'");

        if (selected == null) {
            showWarning(hallStatusLabel, "Выберите зал");
            return;
        }

        // Убираем иконку из строки для поиска в карте
        String cleanSelected = selected.replace("🔴 ", "").replace("🟢 ", "");
        System.out.println("Очищенная строка: '" + cleanSelected + "'");

        Integer hallId = hallIdMap.get(cleanSelected);
        System.out.println("Найденный hallId: " + hallId);

        if (hallId == null) {
            // Если не нашли, попробуем поискать по-другому
            for (Map.Entry<String, Integer> entry : hallIdMap.entrySet()) {
                System.out.println("В map: '" + entry.getKey() + "' -> " + entry.getValue());
            }
            showError(hallStatusLabel, "Не удалось определить ID зала");
            return;
        }

        String response = UserSender.sendCommand("TOGGLE_HALL_BLOCK:" + hallId);

        if ("OK".equals(response)) {
            showSuccess(hallStatusLabel, "Статус зала изменён");
            loadHalls();
        } else {
            showError(hallStatusLabel, "Ошибка: " + response);
        }
    }


    @FXML
    private void loadFilmsForPrice() {
        if (priceStatusLabel == null) return;

        String response = UserSender.sendCommand("GET_FILMS");
        if (response != null && response.startsWith("FILMS:")) {
            filmForPriceComboBox.getItems().clear();
            String data = response.substring(6);
            String[] entries = data.split(";");
            for (String entry : entries) {
                if (!entry.isEmpty()) {
                    String[] parts = entry.split("\\|");
                    if (parts.length >= 2) {
                        filmForPriceComboBox.getItems().add(parts[1]);
                    }
                }
            }
            showInfo(priceStatusLabel, "Загружено фильмов: " + filmForPriceComboBox.getItems().size());
        } else {
            showError(priceStatusLabel, "Ошибка загрузки фильмов");
        }
    }

    @FXML
    private void updatePrice() {
        if (priceStatusLabel == null) return;

        String film = filmForPriceComboBox.getValue();
        String basePrice = basePriceField.getText();
        String vipPrice = vipPriceField.getText();
        String discount = discountField.getText();

        if (film == null) {
            showWarning(priceStatusLabel, "Выберите фильм");
            return;
        }

        String response = UserSender.sendCommand("UPDATE_PRICE:" + film + ":" + basePrice + ":" + vipPrice + ":" + discount);

        if ("PRICE_UPDATED".equals(response)) {
            showSuccess(priceStatusLabel, "Цены обновлены!");
            basePriceField.clear();
            vipPriceField.clear();
            discountField.clear();
        } else {
            showError(priceStatusLabel, "Ошибка: " + response);
        }
    }
    @FXML
    private void toggleBlockUser() {
        UserItem selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning(userStatusLabel, "Выберите пользователя");
            return;
        }

        String response = UserSender.sendCommand("TOGGLE_BLOCK_USER:" + selected.getId());

        if ("BLOCKED".equals(response)) {
            showSuccess(userStatusLabel, "Пользователь заблокирован");
        } else if ("UNBLOCKED".equals(response)) {
            showSuccess(userStatusLabel, "Пользователь разблокирован");
        } else {
            showError(userStatusLabel, "Ошибка: " + response);
        }
        loadUsers();
    }

    @FXML
    private void loadStats() {
        if (statsArea == null) return;

        showInfo(userStatusLabel, "Загрузка статистики...");
        String response = UserSender.sendCommand("GET_STATS");

        System.out.println("=== ЗАГРУЗКА СТАТИСТИКИ ===");
        System.out.println("Ответ от сервера: [" + response + "]");

        if (response != null && response.startsWith("STATS:")) {
            String stats = response.substring(6);
            System.out.println("Статистика после STATS: [" + stats + "]");

            if (stats.isEmpty() || stats.equals("|")) {
                statsArea.setText("Нет данных для отображения");
            } else {

                String formattedStats = stats.replace("|", "\n");
                statsArea.setText(formattedStats);
            }
            showSuccess(userStatusLabel, "Статистика обновлена");
        } else {
            statsArea.setText("Ошибка загрузки статистики: " + response);
            showError(userStatusLabel, "Ошибка загрузки");
        }
    }

    @FXML
    private void handleExit() {
        System.exit(0);
    }


    public static class UserItem {
        private final javafx.beans.property.IntegerProperty id;
        private final javafx.beans.property.StringProperty username;
        private final javafx.beans.property.StringProperty email;
        private final javafx.beans.property.StringProperty phone;
        private final javafx.beans.property.StringProperty role;
        private final javafx.beans.property.StringProperty status;

        public UserItem(int id, String username, String email, String phone, String role, String status) {
            this.id = new javafx.beans.property.SimpleIntegerProperty(id);
            this.username = new javafx.beans.property.SimpleStringProperty(username);
            this.email = new javafx.beans.property.SimpleStringProperty(email);
            this.phone = new javafx.beans.property.SimpleStringProperty(phone);
            this.role = new javafx.beans.property.SimpleStringProperty(role);
            this.status = new javafx.beans.property.SimpleStringProperty(status);
        }
        public String getStatus() { return status.get(); }
        public javafx.beans.property.StringProperty statusProperty() { return status; }

        public int getId() { return id.get(); }
        public javafx.beans.property.IntegerProperty idProperty() { return id; }
        public javafx.beans.property.StringProperty usernameProperty() { return username; }
        public javafx.beans.property.StringProperty emailProperty() { return email; }
        public javafx.beans.property.StringProperty phoneProperty() { return phone; }
        public javafx.beans.property.StringProperty roleProperty() { return role; }
    }
}