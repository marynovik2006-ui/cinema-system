package client;

import javafx.scene.control.Label;
import javafx.stage.Stage;

public abstract class AbstractController {

    protected Stage primaryStage;

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    // Методы для отображения сообщений
    protected void showError(Label label, String message) {
        if (label != null) {
            label.setStyle("-fx-text-fill: #e74c3c;");
            label.setText( message);
        }
        System.err.println("ERROR: " + message);
    }

    protected void showSuccess(Label label, String message) {
        if (label != null) {
            label.setStyle("-fx-text-fill: #27ae60;");
            label.setText( message);
        }
        System.out.println("SUCCESS: " + message);
    }

    protected void showInfo(Label label, String message) {
        if (label != null) {
            label.setStyle("-fx-text-fill: #3498db;");
            label.setText( message);
        }
        System.out.println("INFO: " + message);
    }

    protected void showWarning(Label label, String message) {
        if (label != null) {
            label.setStyle("-fx-text-fill: #f39c12;");
            label.setText(message);
        }
        System.out.println("WARNING: " + message);
    }


    public abstract void initialize();
}