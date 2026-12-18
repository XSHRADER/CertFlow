package com.medicalcert.app.dao;

import com.medicalcert.app.model.Doctor;
import com.medicalcert.app.model.PatientDoctorRecord;
import com.medicalcert.app.utils.DatabaseConnection;
import com.medicalcert.app.utils.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AdminDAO {

    private static final String SELECT_DOCTORS_SQL =
            "SELECT doctor_id, name, password, specialization, hospital_id FROM doctor ORDER BY doctor_id";

    private static final String INSERT_DOCTOR_SQL =
            "INSERT INTO doctor (doctor_id, name, password, specialization, hospital_id) VALUES (?, ?, ?, ?, 1)";

        private static final String NEXT_DOCTOR_ID_SQL =
            "SELECT COALESCE(MAX(doctor_id), 0) + 1 AS next_id FROM doctor";

    private static final String SELECT_PATIENTS_BY_DOCTOR_SQL =
            "SELECT p.patient_id, p.name AS patient_name, p.age, p.gender, d.doctor_id, d.name AS doctor_name "
                    + "FROM patient p "
                + "LEFT JOIN doctor d ON d.doctor_id = COALESCE(p.created_by_doctor_id, ("
                + "    SELECT mc.doctor_id FROM medical_certificate mc "
                + "    WHERE mc.patient_id = p.patient_id "
                + "    ORDER BY mc.issue_date DESC, mc.certificate_id DESC "
                + "    LIMIT 1"
                + ")) "
                    + "ORDER BY p.patient_id DESC";

    public List<Doctor> getAllDoctors() throws SQLException {
        List<Doctor> doctors = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_DOCTORS_SQL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Doctor doctor = new Doctor();
                doctor.setDoctorId(resultSet.getLong("doctor_id"));
                doctor.setName(resultSet.getString("name"));
                doctor.setPassword(resultSet.getString("password"));
                doctor.setSpecialization(resultSet.getString("specialization"));
                doctor.setHospitalId(resultSet.getLong("hospital_id"));
                doctors.add(doctor);
            }
        }

        return doctors;
    }

    public void addDoctor(long doctorId, String doctorName, String department, String password) throws SQLException {
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_DOCTOR_SQL)) {

            statement.setLong(1, doctorId);
            statement.setString(2, doctorName);
            statement.setString(3, PasswordHasher.hash(password));
            statement.setString(4, department);
            statement.executeUpdate();
        }
    }

    public long getNextDoctorId() throws SQLException {
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(NEXT_DOCTOR_ID_SQL);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getLong("next_id");
            }
            return 1L;
        }
    }

    public List<PatientDoctorRecord> getAllPatientsByDoctor() throws SQLException {
        List<PatientDoctorRecord> records = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_PATIENTS_BY_DOCTOR_SQL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                PatientDoctorRecord record = new PatientDoctorRecord();
                record.setPatientId(resultSet.getLong("patient_id"));
                record.setPatientName(resultSet.getString("patient_name"));
                record.setAge(resultSet.getInt("age"));
                record.setGender(resultSet.getString("gender"));

                long doctorId = resultSet.getLong("doctor_id");
                record.setDoctorId(resultSet.wasNull() ? null : doctorId);
                record.setDoctorName(resultSet.getString("doctor_name"));
                records.add(record);
            }
        }

        return records;
    }
}
