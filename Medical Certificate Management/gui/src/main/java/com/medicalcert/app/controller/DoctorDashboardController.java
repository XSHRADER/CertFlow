package com.medicalcert.app.controller;

import com.medicalcert.app.dao.CertificateDAO;
import com.medicalcert.app.dao.PatientDAO;
import com.medicalcert.app.model.Medical_Certificate;
import com.medicalcert.app.model.Patient;
import com.medicalcert.app.utils.AsyncExecutor;
import com.medicalcert.app.utils.PasswordHasher;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXMLLoader;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class DoctorDashboardController {

    @FXML
    private TextField newPatientIdField;

    @FXML
    private TextField newPatientNameField;

    @FXML
    private TextField newPatientAgeField;

    @FXML
    private ComboBox<String> newPatientGenderCombo;

    @FXML
    private ComboBox<Patient> patientSelectorCombo;

    @FXML
    private TextArea diagnosisArea;

    @FXML
    private TextField leaveDaysField;

    private final PatientDAO patientDAO = new PatientDAO();
    private final CertificateDAO certificateDAO = new CertificateDAO();
    private long loggedInDoctorId;

    @FXML
    private void initialize() {
        newPatientGenderCombo.setItems(FXCollections.observableArrayList("Male", "Female", "Other"));
        loadPatientContextAsync();
    }

    public void setLoggedInDoctorId(long loggedInDoctorId) {
        this.loggedInDoctorId = loggedInDoctorId;
    }

    @FXML
    private void handleAddPatient() {
        try {
            String patientIdText = newPatientIdField.getText();
            String name = newPatientNameField.getText();
            String gender = newPatientGenderCombo.getValue();

            if (patientIdText == null || patientIdText.isBlank() || name == null || name.isBlank() || gender == null || gender.isBlank()) {
                showAlert(Alert.AlertType.ERROR, "Validation Error", "Patient ID, name and gender are required.");
                return;
            }

            long enteredPatientId = Long.parseLong(patientIdText.trim());
            int age = Integer.parseInt(newPatientAgeField.getText().trim());

            Patient patient = new Patient();
            patient.setName(name.trim());
            patient.setAge(age);
            patient.setGender(gender);
            String temporaryPassword = PasswordHasher.temporaryPassword();
            patient.setPassword(temporaryPassword);

            CompletableFuture
                    .supplyAsync(() -> {
                        try {
                            long expectedPatientId = patientDAO.getNextPatientId();
                            if (enteredPatientId != expectedPatientId) {
                                return AddPatientResult.invalid(expectedPatientId);
                            }

                            long newPatientId = patientDAO.createPatient(patient, loggedInDoctorId, enteredPatientId);
                            return AddPatientResult.success(newPatientId);
                        } catch (SQLException exception) {
                            throw new RuntimeException(exception);
                        }
                    }, AsyncExecutor.getExecutor())
                    .whenComplete((result, throwable) -> Platform.runLater(() -> {
                        if (throwable != null) {
                            Throwable cause = throwable.getCause() == null ? throwable : throwable.getCause();
                            String message = cause instanceof SQLException
                                    ? cause.getMessage()
                                    : "Unable to add patient due to an unexpected error.";
                            showAlert(Alert.AlertType.ERROR, "Database Error", message);
                            return;
                        }

                        if (!result.success) {
                            showAlert(Alert.AlertType.ERROR, "Validation Error",
                                    "Patient ID must be the next sequential ID: " + result.expectedId);
                            newPatientIdField.setText(String.valueOf(result.expectedId));
                            return;
                        }

                        showAlert(Alert.AlertType.INFORMATION, "Success",
                                "Patient added successfully. Patient ID: " + result.newId + ". Temporary password (shown only once): " + temporaryPassword);
                        clearPatientForm();
                        loadPatientContextAsync();
                    }));
        } catch (NumberFormatException exception) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Patient ID and Age must be valid numbers.");
        }
    }

    @FXML
    private void handleGenerateCertificate() {
        try {
            if (loggedInDoctorId <= 0) {
                showAlert(Alert.AlertType.ERROR, "Authentication Error", "Invalid doctor session.");
                return;
            }

            Patient selectedPatient = patientSelectorCombo.getValue();
            if (selectedPatient == null) {
                showAlert(Alert.AlertType.ERROR, "Validation Error", "Select an existing patient first.");
                return;
            }

            String diagnosis = diagnosisArea.getText();
            if (diagnosis == null || diagnosis.isBlank()) {
                showAlert(Alert.AlertType.ERROR, "Validation Error", "Diagnosis is required.");
                return;
            }

            int leaveDays = Integer.parseInt(leaveDaysField.getText().trim());

            CompletableFuture
                    .supplyAsync(() -> {
                        try {
                            // Keep creator-doctor ownership synced for legacy rows where it may be null.
                            patientDAO.assignDoctorIfMissing(selectedPatient.getPatientId(), loggedInDoctorId);

                            Medical_Certificate certificate = new Medical_Certificate();
                            certificate.setPatientId(selectedPatient.getPatientId());
                            certificate.setDoctorId(loggedInDoctorId);
                            certificate.setIssueDate(LocalDate.now());
                            certificate.setDiagnosis(diagnosis.trim());
                            certificate.setLeaveDays(leaveDays);

                            return certificateDAO.issueCertificate(certificate);
                        } catch (SQLException exception) {
                            throw new RuntimeException(exception);
                        }
                    }, AsyncExecutor.getExecutor())
                    .whenComplete((issued, throwable) -> Platform.runLater(() -> {
                        if (throwable != null) {
                            Throwable cause = throwable.getCause() == null ? throwable : throwable.getCause();
                            String message = cause instanceof SQLException
                                    ? cause.getMessage()
                                    : "Unable to generate certificate due to an unexpected error.";
                            showAlert(Alert.AlertType.ERROR, "Database Error", message);
                            return;
                        }

                        if (Boolean.TRUE.equals(issued)) {
                            showAlert(Alert.AlertType.INFORMATION, "Success", "Medical certificate generated successfully.");
                            diagnosisArea.clear();
                            leaveDaysField.clear();
                        } else {
                            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to generate certificate.");
                        }
                    }));
        } catch (NumberFormatException exception) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Leave days must be a valid number.");
        }
    }

    @FXML
    private void handleRefreshPatients() {
        loadPatientContextAsync();
    }

    @FXML
    private void handleLogout() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/Welcome.fxml"));
            Stage stage = (Stage) patientSelectorCombo.getScene().getWindow();
            stage.setScene(new Scene(root, 560, 420));
            stage.setTitle("Medical Certificate Management System");
            stage.setMaximized(true);
            stage.centerOnScreen();
        } catch (IOException exception) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Unable to return to welcome page.");
        }
    }

    private void clearPatientForm() {
        newPatientIdField.clear();
        newPatientNameField.clear();
        newPatientAgeField.clear();
        newPatientGenderCombo.getSelectionModel().clearSelection();
    }

    private void loadPatientContextAsync() {
        CompletableFuture
                .supplyAsync(() -> {
                    try {
                        List<Patient> patients = patientDAO.getAllPatients();
                        long nextId = patientDAO.getNextPatientId();
                        return new PatientContext(patients, nextId);
                    } catch (SQLException exception) {
                        throw new RuntimeException(exception);
                    }
                }, AsyncExecutor.getExecutor())
                .whenComplete((context, throwable) -> Platform.runLater(() -> {
                    if (throwable != null) {
                        Throwable cause = throwable.getCause() == null ? throwable : throwable.getCause();
                        String message = cause instanceof SQLException
                                ? cause.getMessage()
                                : "Unable to load patients due to an unexpected error.";
                        showAlert(Alert.AlertType.ERROR, "Database Error", message);
                        return;
                    }

                    patientSelectorCombo.setItems(FXCollections.observableArrayList(context.patients));
                    newPatientIdField.setText(String.valueOf(context.nextPatientId));
                }));
    }

    private static final class PatientContext {
        private final List<Patient> patients;
        private final long nextPatientId;

        private PatientContext(List<Patient> patients, long nextPatientId) {
            this.patients = patients;
            this.nextPatientId = nextPatientId;
        }
    }

    private static final class AddPatientResult {
        private final boolean success;
        private final long newId;
        private final long expectedId;

        private AddPatientResult(boolean success, long newId, long expectedId) {
            this.success = success;
            this.newId = newId;
            this.expectedId = expectedId;
        }

        private static AddPatientResult success(long newId) {
            return new AddPatientResult(true, newId, -1);
        }

        private static AddPatientResult invalid(long expectedId) {
            return new AddPatientResult(false, -1, expectedId);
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
