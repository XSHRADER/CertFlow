package com.medicalcert.app.controller;

import com.medicalcert.app.dao.AdminDAO;
import com.medicalcert.app.model.Doctor;
import com.medicalcert.app.model.PatientDoctorRecord;
import com.medicalcert.app.utils.AsyncExecutor;
import com.medicalcert.app.utils.PasswordHasher;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXMLLoader;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class AdminDashboardController {

    @FXML
    private TextField doctorIdField;

    @FXML
    private TextField doctorNameField;

    @FXML
    private TextField departmentField;

    @FXML
    private TableView<Doctor> doctorTable;

    @FXML
    private TableColumn<Doctor, Long> doctorIdColumn;

    @FXML
    private TableColumn<Doctor, String> doctorNameColumn;

    @FXML
    private TableColumn<Doctor, String> doctorDepartmentColumn;

    @FXML
    private TableView<PatientDoctorRecord> patientByDoctorTable;

    @FXML
    private TableColumn<PatientDoctorRecord, Long> patientIdColumn;

    @FXML
    private TableColumn<PatientDoctorRecord, String> patientNameColumn;

    @FXML
    private TableColumn<PatientDoctorRecord, String> patientGenderColumn;

    @FXML
    private TableColumn<PatientDoctorRecord, Integer> patientAgeColumn;

    @FXML
    private TableColumn<PatientDoctorRecord, String> assignedDoctorColumn;

    private final AdminDAO adminDAO = new AdminDAO();
    private Timeline autoRefreshTimeline;

    @FXML
    private void initialize() {
        doctorIdColumn.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getDoctorId()));
        doctorNameColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        doctorDepartmentColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSpecialization()));

        patientIdColumn.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getPatientId()));
        patientNameColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPatientName()));
        patientGenderColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getGender()));
        patientAgeColumn.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getAge()));
        assignedDoctorColumn.setCellValueFactory(data -> {
            Long id = data.getValue().getDoctorId();
            String name = data.getValue().getDoctorName();
            if (id == null || name == null) {
                return new SimpleStringProperty("Not Assigned");
            }
            return new SimpleStringProperty(id + " - " + name);
        });

        refreshAllData();
        startAutoRefresh();
    }

    @FXML
    private void handleAddDoctor() {
        try {
            String idText = doctorIdField.getText();
            String name = doctorNameField.getText();
            String department = departmentField.getText();

            if (idText == null || idText.isBlank() || name == null || name.isBlank() || department == null || department.isBlank()) {
                showAlert(Alert.AlertType.ERROR, "Validation Error", "Doctor ID, Doctor Name, and Department are required.");
                return;
            }

            long doctorId = Long.parseLong(idText.trim());
            String temporaryPassword = PasswordHasher.temporaryPassword();

            CompletableFuture
                    .supplyAsync(() -> {
                        try {
                            long expectedDoctorId = adminDAO.getNextDoctorId();
                            if (doctorId != expectedDoctorId) {
                                return AddDoctorResult.invalid(expectedDoctorId);
                            }

                            adminDAO.addDoctor(doctorId, name.trim(), department.trim(), temporaryPassword);
                            return AddDoctorResult.success();
                        } catch (SQLException exception) {
                            throw new RuntimeException(exception);
                        }
                    }, AsyncExecutor.getExecutor())
                    .whenComplete((result, throwable) -> Platform.runLater(() -> {
                        if (throwable != null) {
                            Throwable cause = throwable.getCause() == null ? throwable : throwable.getCause();
                            String message = cause instanceof SQLException
                                    ? cause.getMessage()
                                    : "Unable to add doctor due to an unexpected error.";
                            showAlert(Alert.AlertType.ERROR, "Database Error", message);
                            return;
                        }

                        if (!result.success) {
                            showAlert(Alert.AlertType.ERROR, "Validation Error",
                                    "Doctor ID must be the next sequential ID: " + result.expectedId);
                            doctorIdField.setText(String.valueOf(result.expectedId));
                            return;
                        }

                        showAlert(Alert.AlertType.INFORMATION, "Success", "Doctor added successfully. Temporary password (shown only once): " + temporaryPassword);
                        doctorNameField.clear();
                        departmentField.clear();
                        refreshAllData();
                    }));
        } catch (NumberFormatException exception) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Doctor ID must be numeric.");
        }
    }

    @FXML
    private void handleRefresh() {
        refreshAllData();
    }

    @FXML
    private void handleLogout() {
        try {
            if (autoRefreshTimeline != null) {
                autoRefreshTimeline.stop();
            }
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/Welcome.fxml"));
            Stage stage = (Stage) doctorTable.getScene().getWindow();
            stage.setScene(new Scene(root, 560, 420));
            stage.setTitle("Medical Certificate Management System");
            stage.setMaximized(true);
            stage.centerOnScreen();
        } catch (IOException exception) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Unable to return to welcome page.");
        }
    }

    private void refreshAllData() {
        CompletableFuture
                .supplyAsync(() -> {
                    try {
                        List<Doctor> doctors = adminDAO.getAllDoctors();
                        List<PatientDoctorRecord> records = adminDAO.getAllPatientsByDoctor();
                        long nextId = adminDAO.getNextDoctorId();
                        return new AdminData(doctors, records, nextId);
                    } catch (SQLException exception) {
                        throw new RuntimeException(exception);
                    }
                }, AsyncExecutor.getExecutor())
                .whenComplete((data, throwable) -> Platform.runLater(() -> {
                    if (throwable != null) {
                        Throwable cause = throwable.getCause() == null ? throwable : throwable.getCause();
                        String message = cause instanceof SQLException
                                ? cause.getMessage()
                                : "Unable to refresh admin data due to an unexpected error.";
                        showAlert(Alert.AlertType.ERROR, "Database Error", message);
                        return;
                    }

                    doctorTable.setItems(FXCollections.observableArrayList(data.doctors));
                    patientByDoctorTable.setItems(FXCollections.observableArrayList(data.patientRecords));
                    doctorIdField.setText(String.valueOf(data.nextDoctorId));
                }));
    }

    private void startAutoRefresh() {
        autoRefreshTimeline = new Timeline(new KeyFrame(Duration.seconds(5), event -> refreshAllData()));
        autoRefreshTimeline.setCycleCount(Timeline.INDEFINITE);
        autoRefreshTimeline.play();
    }

    private static final class AdminData {
        private final List<Doctor> doctors;
        private final List<PatientDoctorRecord> patientRecords;
        private final long nextDoctorId;

        private AdminData(List<Doctor> doctors, List<PatientDoctorRecord> patientRecords, long nextDoctorId) {
            this.doctors = doctors;
            this.patientRecords = patientRecords;
            this.nextDoctorId = nextDoctorId;
        }
    }

    private static final class AddDoctorResult {
        private final boolean success;
        private final long expectedId;

        private AddDoctorResult(boolean success, long expectedId) {
            this.success = success;
            this.expectedId = expectedId;
        }

        private static AddDoctorResult success() {
            return new AddDoctorResult(true, -1);
        }

        private static AddDoctorResult invalid(long expectedId) {
            return new AddDoctorResult(false, expectedId);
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
