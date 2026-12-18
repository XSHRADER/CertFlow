package com.medicalcert.app.dao;

import com.medicalcert.app.model.Patient;
import com.medicalcert.app.utils.DatabaseConnection;
import com.medicalcert.app.utils.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {

    private static final String INSERT_PATIENT_SQL =
        "INSERT INTO patient (patient_id, name, password, age, gender, created_by_doctor_id) VALUES (?, ?, ?, ?, ?, ?)";

    private static final String NEXT_PATIENT_ID_SQL =
        "SELECT COALESCE(MAX(patient_id), 0) + 1 AS next_id FROM patient";

    private static final String SELECT_PATIENTS_SQL =
        "SELECT patient_id, name, password, age, gender, created_by_doctor_id FROM patient ORDER BY patient_id";

    private static final String AUTH_PATIENT_SQL =
        "SELECT patient_id, name, password, age, gender, created_by_doctor_id FROM patient WHERE patient_id = ?";

    private static final String ASSIGN_DOCTOR_IF_MISSING_SQL =
        "UPDATE patient SET created_by_doctor_id = ? WHERE patient_id = ? AND created_by_doctor_id IS NULL";

    public long getNextPatientId() throws SQLException {
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(NEXT_PATIENT_ID_SQL);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getLong("next_id");
            }
            return 1L;
        }
    }

    public long createPatient(Patient patient, long createdByDoctorId, long patientId) throws SQLException {
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_PATIENT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            statement.setLong(1, patientId);
            statement.setString(2, patient.getName());
            statement.setString(3, PasswordHasher.hash(patient.getPassword()));
            statement.setInt(4, patient.getAge());
            statement.setString(5, patient.getGender());
            statement.setLong(6, createdByDoctorId);

            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new SQLException("Patient creation failed.");
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new SQLException("Patient ID generation failed.");
            }
        }
    }

    public List<Patient> getAllPatients() throws SQLException {
        List<Patient> patients = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_PATIENTS_SQL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Patient patient = new Patient();
                patient.setPatientId(resultSet.getLong("patient_id"));
                patient.setName(resultSet.getString("name"));
                patient.setPassword(resultSet.getString("password"));
                patient.setAge(resultSet.getInt("age"));
                patient.setGender(resultSet.getString("gender"));
                long creatorId = resultSet.getLong("created_by_doctor_id");
                patient.setCreatedByDoctorId(resultSet.wasNull() ? null : creatorId);
                patients.add(patient);
            }
        }
        return patients;
    }

    public Patient authenticatePatient(long patientId, String password) throws SQLException {
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(AUTH_PATIENT_SQL)) {

            statement.setLong(1, patientId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next() || !PasswordHasher.verify(password, resultSet.getString("password"))) {
                    return null;
                }

                Patient patient = new Patient();
                patient.setPatientId(resultSet.getLong("patient_id"));
                patient.setName(resultSet.getString("name"));
                patient.setPassword(resultSet.getString("password"));
                patient.setAge(resultSet.getInt("age"));
                patient.setGender(resultSet.getString("gender"));
                long creatorId = resultSet.getLong("created_by_doctor_id");
                patient.setCreatedByDoctorId(resultSet.wasNull() ? null : creatorId);
                return patient;
            }
        }
    }

    public void assignDoctorIfMissing(long patientId, long doctorId) throws SQLException {
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(ASSIGN_DOCTOR_IF_MISSING_SQL)) {

            statement.setLong(1, doctorId);
            statement.setLong(2, patientId);
            statement.executeUpdate();
        }
    }
}
