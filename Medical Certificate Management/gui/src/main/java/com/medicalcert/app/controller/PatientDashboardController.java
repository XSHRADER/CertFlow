package com.medicalcert.app.controller;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import com.medicalcert.app.dao.CertificateDAO;
import com.medicalcert.app.model.CertificateRecord;
import com.medicalcert.app.model.Patient;
import com.medicalcert.app.utils.AsyncExecutor;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXMLLoader;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class PatientDashboardController {

    @FXML
    private Label patientInfoLabel;

    @FXML
    private TableView<CertificateRecord> certificateTable;

    @FXML
    private TableColumn<CertificateRecord, Long> certIdColumn;

    @FXML
    private TableColumn<CertificateRecord, String> doctorColumn;

    @FXML
    private TableColumn<CertificateRecord, String> dateColumn;

    @FXML
    private TableColumn<CertificateRecord, String> diagnosisColumn;

    @FXML
    private TableColumn<CertificateRecord, Integer> leaveDaysColumn;

    private final CertificateDAO certificateDAO = new CertificateDAO();
    private Patient loggedInPatient;

    @FXML
    private void initialize() {
        certIdColumn.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getCertificateId()));
        doctorColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDoctorName()));
        dateColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getIssueDate().toString()));
        diagnosisColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDiagnosis()));
        leaveDaysColumn.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getLeaveDays()));
    }

    public void initializePatientSession(Patient patient) {
        this.loggedInPatient = patient;
        patientInfoLabel.setText("Logged in as: " + patient.getPatientId() + " - " + patient.getName());
        loadCertificates();
    }

    @FXML
    private void handleRefresh() {
        loadCertificates();
    }

    @FXML
    private void handleDownloadPdf() {
        CertificateRecord selected = certificateTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.ERROR, "Selection Required", "Select a certificate first.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Medical Certificate PDF");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF files", "*.pdf"));
        fileChooser.setInitialFileName("certificate_" + selected.getCertificateId() + ".pdf");

        File file = fileChooser.showSaveDialog(certificateTable.getScene().getWindow());
        if (file == null) {
            return;
        }

        CompletableFuture
                .runAsync(() -> {
                    try {
                        writeCertificatePdf(selected, file);
                    } catch (IOException | DocumentException exception) {
                        throw new RuntimeException(exception);
                    }
                }, AsyncExecutor.getExecutor())
                .whenComplete((unused, throwable) -> Platform.runLater(() -> {
                    if (throwable != null) {
                        Throwable cause = throwable.getCause() == null ? throwable : throwable.getCause();
                        showAlert(Alert.AlertType.ERROR, "PDF Error", "Unable to generate PDF: " + cause.getMessage());
                        return;
                    }

                    showAlert(Alert.AlertType.INFORMATION, "Download Complete", "PDF saved to: " + file.getAbsolutePath());
                }));
    }

    @FXML
    private void handleLogout() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/Welcome.fxml"));
            Stage stage = (Stage) certificateTable.getScene().getWindow();
            stage.setScene(new Scene(root, 560, 380));
            stage.setTitle("Medical Certificate Management System");
            stage.setMaximized(true);
            stage.centerOnScreen();
        } catch (IOException exception) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Unable to return to welcome page.");
        }
    }

    private void loadCertificates() {
        if (loggedInPatient == null) {
            return;
        }

        CompletableFuture
                .supplyAsync(() -> {
                    try {
                        return certificateDAO.getCertificatesByPatientId(loggedInPatient.getPatientId());
                    } catch (SQLException exception) {
                        throw new RuntimeException(exception);
                    }
                }, AsyncExecutor.getExecutor())
                .whenComplete((records, throwable) -> Platform.runLater(() -> {
                    if (throwable != null) {
                        Throwable cause = throwable.getCause() == null ? throwable : throwable.getCause();
                        String message = cause instanceof SQLException
                                ? cause.getMessage()
                                : "Unable to load certificates due to an unexpected error.";
                        showAlert(Alert.AlertType.ERROR, "Database Error", message);
                        return;
                    }

                    certificateTable.setItems(FXCollections.observableArrayList(records));
                }));
    }

    private void writeCertificatePdf(CertificateRecord record, File file) throws IOException, DocumentException {
        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(file));
        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
        Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 12);

        document.add(new Paragraph("Medical Certificate", titleFont));
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Certificate ID: " + record.getCertificateId(), bodyFont));
        document.add(new Paragraph("Issue Date: " + record.getIssueDate(), bodyFont));
        document.add(new Paragraph("Patient: " + record.getPatientId() + " - " + record.getPatientName(), bodyFont));
        document.add(new Paragraph("Doctor: " + record.getDoctorId() + " - " + record.getDoctorName(), bodyFont));
        document.add(new Paragraph("Diagnosis: " + record.getDiagnosis(), bodyFont));
        document.add(new Paragraph("Leave Days: " + record.getLeaveDays(), bodyFont));

        document.close();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
