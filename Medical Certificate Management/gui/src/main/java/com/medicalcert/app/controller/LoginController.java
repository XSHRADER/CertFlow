package com.medicalcert.app.controller;

import com.medicalcert.app.dao.DoctorDAO;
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

public class LoginController {

    @FXML
    private TextField doctorIdField;

    @FXML
    private PasswordField passwordField;

    private final DoctorDAO doctorDAO = new DoctorDAO();

    @FXML
    private void handleLogin() {
        String doctorId = doctorIdField.getText();
        String password = passwordField.getText();

        if (doctorId == null || doctorId.isBlank()) {
            showAlert(Alert.AlertType.ERROR, "Login Failed", "Doctor ID is required.");
            return;
        }

        if (password == null || password.isBlank()) {
            showAlert(Alert.AlertType.ERROR, "Login Failed", "Password is required.");
            return;
        }

        try {
            long parsedDoctorId = Long.parseLong(doctorId.trim());
            boolean authenticated = doctorDAO.authenticateDoctor(parsedDoctorId, password);

            if (!authenticated) {
                showAlert(Alert.AlertType.ERROR, "Login Failed", "Invalid Doctor ID or Password.");
                return;
            }

            System.out.println("Login Successful");
            openDashboard(parsedDoctorId);
        } catch (NumberFormatException exception) {
            showAlert(Alert.AlertType.ERROR, "Login Failed", "Doctor ID must be a valid number.");
        } catch (SQLException exception) {
            showAlert(Alert.AlertType.ERROR, "Database Error", exception.getMessage());
        } catch (IOException exception) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Unable to open dashboard.");
        }
    }

    private void openDashboard(long doctorId) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Dashboard.fxml"));
        Parent root = loader.load();

        DashboardController dashboardController = loader.getController();
        dashboardController.setLoggedInDoctorId(doctorId);

        Stage stage = (Stage) doctorIdField.getScene().getWindow();
        stage.setScene(new Scene(root, 720, 500));
        stage.setTitle("Medical Certificate Dashboard");
        stage.centerOnScreen();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
