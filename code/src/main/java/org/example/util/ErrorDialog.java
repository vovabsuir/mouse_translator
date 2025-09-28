package org.example.util;

import javafx.scene.control.Alert;

public class ErrorDialog {
    private ErrorDialog() {
        throw new IllegalStateException("Utility class");
    }

    public static void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
