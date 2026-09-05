package com.medicalcert.app.controller;

import com.medicalcert.app.dao.PatientDAO;
import com.medicalcert.app.model.Patient;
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

public class PatientLoginController {

    @FXML
    private TextField patientIdField;

    @FXML
    private PasswordField passwordField;

    private final PatientDAO patientDAO = new PatientDAO();

    @FXML
    private void handlePatientLogin() {
        String patientIdText = patientIdField.getText();
        String password = passwordField.getText();

        if (patientIdText == null || patientIdText.isBlank()) {
            showAlert(Alert.AlertType.ERROR, "Login Failed", "Patient ID is required.");
            return;
        }

        if (password == null || password.isBlank()) {
            showAlert(Alert.AlertType.ERROR, "Login Failed", "Password is required.");
            return;
        }

        try {
            long patientId = Long.parseLong(patientIdText.trim());
            setBusy(true);

            CompletableFuture
                    .supplyAsync(() -> {
                        try {
                            return patientDAO.authenticatePatient(patientId, password);
                        } catch (SQLException exception) {
                            throw new RuntimeException(exception);
                        }
                    }, AsyncExecutor.getExecutor())
                    .whenComplete((patient, throwable) -> Platform.runLater(() -> {
                        setBusy(false);

                        if (throwable != null) {
                            Throwable cause = throwable.getCause() == null ? throwable : throwable.getCause();
                            String message = cause instanceof SQLException
                                    ? cause.getMessage()
                                    : "Authentication failed due to an unexpected error.";
                            showAlert(Alert.AlertType.ERROR, "Database Error", message);
                            return;
                        }

                        if (patient == null) {
                            showAlert(Alert.AlertType.ERROR, "Login Failed", "Invalid Patient ID or Password.");
                            return;
                        }

                        try {
                            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/PatientDashboard.fxml"));
                            Parent root = loader.load();
                            PatientDashboardController controller = loader.getController();
                            controller.initializePatientSession(patient);

                            Stage stage = (Stage) patientIdField.getScene().getWindow();
                            stage.setScene(new Scene(root, 980, 620));
                            stage.setTitle("Patient Dashboard");
                            stage.setMaximized(true);
                            stage.centerOnScreen();
                        } catch (IOException exception) {
                            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Unable to open patient dashboard.");
                        }
                    }));
        } catch (NumberFormatException exception) {
            showAlert(Alert.AlertType.ERROR, "Login Failed", "Patient ID must be numeric.");
        }
    }

    private void setBusy(boolean busy) {
        patientIdField.setDisable(busy);
        passwordField.setDisable(busy);
    }

    @FXML
    private void goBack() {
        navigateTo("/fxml/Welcome.fxml", "Medical Certificate Management System", 560, 420);
    }

    private void navigateTo(String fxmlPath, String title, int width, int height) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) patientIdField.getScene().getWindow();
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
