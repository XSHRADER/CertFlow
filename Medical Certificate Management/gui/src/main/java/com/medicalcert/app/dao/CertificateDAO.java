package com.medicalcert.app.dao;

import com.medicalcert.app.model.CertificateRecord;
import com.medicalcert.app.model.Medical_Certificate;
import com.medicalcert.app.model.Patient;
import com.medicalcert.app.utils.DatabaseConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CertificateDAO {

    private static final String INSERT_PATIENT_SQL =
        "INSERT INTO patient (name, password, age, gender) VALUES (?, ?, ?, ?)";

    private static final String INSERT_CERTIFICATE_SQL =
            "INSERT INTO medical_certificate (patient_id, doctor_id, issue_date, diagnosis, leave_days) "
                    + "VALUES (?, ?, ?, ?, ?)";

    private static final String SELECT_CERTIFICATES_BY_PATIENT_SQL =
        "SELECT mc.certificate_id, mc.patient_id, p.name AS patient_name, mc.doctor_id, d.name AS doctor_name, "
            + "mc.issue_date, mc.diagnosis, mc.leave_days "
            + "FROM medical_certificate mc "
            + "JOIN patient p ON p.patient_id = mc.patient_id "
            + "JOIN doctor d ON d.doctor_id = mc.doctor_id "
            + "WHERE mc.patient_id = ? "
            + "ORDER BY mc.issue_date DESC, mc.certificate_id DESC";

    public int createPatient(Patient patient) {
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_PATIENT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, patient.getName());
        statement.setString(2, "123");
        statement.setInt(3, patient.getAge());
        statement.setString(4, patient.getGender());

            int rows = statement.executeUpdate();
            if (rows == 0) {
                return -1;
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            return -1;
        } catch (SQLException exception) {
            System.err.println("Error while creating patient: " + exception.getMessage());
            return -1;
        }
    }

    public boolean issueCertificate(Medical_Certificate cert) {
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_CERTIFICATE_SQL)) {

            LocalDate issueDate = cert.getIssueDate() == null ? LocalDate.now() : cert.getIssueDate();

            statement.setLong(1, cert.getPatientId());
            statement.setLong(2, cert.getDoctorId());
            statement.setDate(3, Date.valueOf(issueDate));
            statement.setString(4, cert.getDiagnosis());
            statement.setInt(5, cert.getLeaveDays());

            int rows = statement.executeUpdate();
            return rows > 0;
        } catch (SQLException exception) {
            System.err.println("Error while issuing certificate: " + exception.getMessage());
            return false;
        }
    }

    public List<CertificateRecord> getCertificatesByPatientId(long patientId) throws SQLException {
        List<CertificateRecord> records = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_CERTIFICATES_BY_PATIENT_SQL)) {

            statement.setLong(1, patientId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    CertificateRecord record = new CertificateRecord();
                    record.setCertificateId(resultSet.getLong("certificate_id"));
                    record.setPatientId(resultSet.getLong("patient_id"));
                    record.setPatientName(resultSet.getString("patient_name"));
                    record.setDoctorId(resultSet.getLong("doctor_id"));
                    record.setDoctorName(resultSet.getString("doctor_name"));
                    record.setIssueDate(resultSet.getDate("issue_date").toLocalDate());
                    record.setDiagnosis(resultSet.getString("diagnosis"));
                    record.setLeaveDays(resultSet.getInt("leave_days"));
                    records.add(record);
                }
            }
        }

        return records;
    }
}
