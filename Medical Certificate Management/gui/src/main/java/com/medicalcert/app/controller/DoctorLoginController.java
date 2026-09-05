package com.medicalcert.app.controller;

import com.medicalcert.app.dao.DoctorDAO;
import com.medicalcert.app.utils.AsyncExecutor;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.concurrent.CompletableFuture;

public class DoctorLoginController {

    @FXML
    private TextField doctorIdField;

    @FXML
    private PasswordField passwordField;

    private final DoctorDAO doctorDAO = new DoctorDAO();

    @FXML
    private void handleDoctorLogin() {
        String doctorIdText = doctorIdField.getText();
        String password = passwordField.getText();

        if (doctorIdText == null || doctorIdText.isBlank()) {
            showAlert(Alert.AlertType.ERROR, "Login Failed", "Doctor ID is required.");
            return;
        }

        if (password == null || password.isBlank()) {
            showAlert(Alert.AlertType.ERROR, "Login Failed", "Password is required.");
            return;
        }

        try {
            long doctorId = Long.parseLong(doctorIdText.trim());
            setBusy(true);

            CompletableFuture
                    .supplyAsync(() -> {
                        try {
                            return doctorDAO.authenticateDoctor(doctorId, password);
                        } catch (SQLException exception) {
                            throw new RuntimeException(exception);
                        }
                    }, AsyncExecutor.getExecutor())
                    .whenComplete((authenticated, throwable) -> Platform.runLater(() -> {
                        setBusy(false);

                        if (throwable != null) {
                            Throwable cause = throwable.getCause() == null ? throwable : throwable.getCause();
                            String message = cause instanceof SQLException
                                    ? cause.getMessage()
                                    : "Authentication failed due to an unexpected error.";
                            showAlert(Alert.AlertType.ERROR, "Database Error", message);
                            return;
                        }

                        if (!Boolean.TRUE.equals(authenticated)) {
                            showAlert(Alert.AlertType.ERROR, "Login Failed", "Invalid Doctor ID or Password.");
                            return;
                        }

                        try {
                            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/DoctorDashboard.fxml"));
                            Parent root = loader.load();
                            DoctorDashboardController controller = loader.getController();
                            controller.setLoggedInDoctorId(doctorId);

                            Stage stage = (Stage) doctorIdField.getScene().getWindow();
                            stage.setScene(new Scene(root, 900, 620));
                            stage.setTitle("Doctor Dashboard");
                            stage.setMaximized(true);
                            stage.centerOnScreen();
                        } catch (IOException exception) {
                            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Unable to open doctor dashboard.");
                        }
                    }));
        } catch (NumberFormatException exception) {
            showAlert(Alert.AlertType.ERROR, "Login Failed", "Doctor ID must be numeric.");
        }
    }

    private void setBusy(boolean busy) {
        doctorIdField.setDisable(busy);
        passwordField.setDisable(busy);
    }

    @FXML
    private void goBack() {
        navigateTo("/fxml/Welcome.fxml", "Medical Certificate Management System", 560, 420);
    }

    private void navigateTo(String fxmlPath, String title, int width, int height) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) doctorIdField.getScene().getWindow();
            stage.setScene(new Scene(root, width, height));
            stage.setTitle(title);
            stage.setMaximized(true);
            stage.centerOnScreen();
        } catch (IOException exception) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Unable to open screen.");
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
