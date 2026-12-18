package com.medicalcert.app.controller;

import com.medicalcert.app.utils.PasswordHasher;
import io.github.cdimascio.dotenv.Dotenv;
import javafx.fxml.FXMLLoader;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;

import java.io.IOException;

public class AdminLoginController {

    @FXML
    private PasswordField passwordField;

    @FXML
    private void handleAdminLogin() {
        String password = passwordField.getText();
        if (password == null || password.isBlank()) {
            showAlert(Alert.AlertType.ERROR, "Login Failed", "Admin password is required.");
            return;
        }

        String adminHash = Dotenv.configure().ignoreIfMalformed().ignoreIfMissing().load().get("ADMIN_PASSWORD_HASH");
        if (adminHash == null || adminHash.isBlank()) {
            showAlert(Alert.AlertType.ERROR, "Login Failed",
                    "Admin login is not set up. Add ADMIN_PASSWORD_HASH to gui/.env (see README).");
            return;
        }

        if (!PasswordHasher.verify(password, adminHash.trim())) {
            showAlert(Alert.AlertType.ERROR, "Login Failed", "Invalid admin password.");
            return;
        }

        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/AdminDashboard.fxml"));
            Stage stage = (Stage) passwordField.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 760));
            stage.setTitle("Admin Dashboard");
            stage.setMaximized(true);
            stage.centerOnScreen();
        } catch (IOException exception) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Unable to open admin dashboard.");
        }
    }

    @FXML
    private void goBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/Welcome.fxml"));
            Stage stage = (Stage) passwordField.getScene().getWindow();
            stage.setScene(new Scene(root, 560, 420));
            stage.setTitle("Medical Certificate Management System");
            stage.setMaximized(true);
            stage.centerOnScreen();
        } catch (IOException exception) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Unable to open welcome page.");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
