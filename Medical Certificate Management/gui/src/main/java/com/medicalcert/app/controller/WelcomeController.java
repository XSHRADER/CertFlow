package com.medicalcert.app.controller;

import javafx.fxml.FXMLLoader;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import java.io.IOException;

public class WelcomeController {

    @FXML
    private Button doctorButton;

    @FXML
    private void openDoctorLogin() {
        switchScene("/fxml/DoctorLogin.fxml", "Doctor Login", doctorButton, 560, 420);
    }

    @FXML
    private void openPatientLogin() {
        switchScene("/fxml/PatientLogin.fxml", "Patient Login", doctorButton, 560, 420);
    }

    @FXML
    private void openAdminDashboard() {
        switchScene("/fxml/AdminLogin.fxml", "Admin Login", doctorButton, 560, 420);
    }

    private void switchScene(String fxmlPath, String title, Button sourceButton, int width, int height) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) sourceButton.getScene().getWindow();
            stage.setScene(new Scene(root, width, height));
            stage.setTitle(title);
            stage.setMaximized(true);
            stage.centerOnScreen();
        } catch (IOException exception) {
            showAlert("Navigation Error", "Unable to open page: " + fxmlPath);
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
