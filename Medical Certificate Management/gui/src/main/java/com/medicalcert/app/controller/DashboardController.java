package com.medicalcert.app.controller;

import com.medicalcert.app.dao.CertificateDAO;
import com.medicalcert.app.model.Medical_Certificate;
import com.medicalcert.app.model.Patient;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.time.LocalDate;

public class DashboardController {

    @FXML
    private TextField patientNameField;

    @FXML
    private TextField ageField;

    @FXML
    private ComboBox<String> genderComboBox;

    @FXML
    private TextArea diagnosisArea;

    @FXML
    private TextField leaveDaysField;

    private final CertificateDAO certificateDAO = new CertificateDAO();

    private long loggedInDoctorId;

    @FXML
    private void initialize() {
        genderComboBox.setItems(FXCollections.observableArrayList("Male", "Female", "Other"));
    }

    @FXML
    private void handleGenerateCertificate() {
        try {
            if (loggedInDoctorId <= 0) {
                showAlert(Alert.AlertType.ERROR, "Authentication Error", "No authenticated doctor session found.");
                return;
            }

            String patientName = patientNameField.getText();
            String gender = genderComboBox.getValue();
            String diagnosis = diagnosisArea.getText();

            if (patientName == null || patientName.isBlank()
                    || gender == null || gender.isBlank()
                    || diagnosis == null || diagnosis.isBlank()) {
                showAlert(Alert.AlertType.ERROR, "Validation Error", "Please fill all required fields.");
                return;
            }

            int age = Integer.parseInt(ageField.getText().trim());
            int leaveDays = Integer.parseInt(leaveDaysField.getText().trim());

            Patient patient = new Patient();
            patient.setName(patientName.trim());
            patient.setAge(age);
            patient.setGender(gender);

            int patientId = certificateDAO.createPatient(patient);
            if (patientId <= 0) {
                showAlert(Alert.AlertType.ERROR, "Database Error", "Unable to save patient details.");
                return;
            }

            Medical_Certificate certificate = new Medical_Certificate();
            certificate.setPatientId(patientId);
            certificate.setDoctorId(loggedInDoctorId);
            certificate.setIssueDate(LocalDate.now());
            certificate.setDiagnosis(diagnosis.trim());
            certificate.setLeaveDays(leaveDays);

            boolean issued = certificateDAO.issueCertificate(certificate);
            if (issued) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Medical certificate generated successfully.");
                clearForm();
            } else {
                showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to issue certificate.");
            }
        } catch (NumberFormatException exception) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", "Age and Leave Days must be valid numbers.");
        } catch (Exception exception) {
            showAlert(Alert.AlertType.ERROR, "Error", "Unexpected error: " + exception.getMessage());
        }
    }

    private void clearForm() {
        patientNameField.clear();
        ageField.clear();
        genderComboBox.getSelectionModel().clearSelection();
        diagnosisArea.clear();
        leaveDaysField.clear();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void setLoggedInDoctorId(long loggedInDoctorId) {
        this.loggedInDoctorId = loggedInDoctorId;
    }
}
