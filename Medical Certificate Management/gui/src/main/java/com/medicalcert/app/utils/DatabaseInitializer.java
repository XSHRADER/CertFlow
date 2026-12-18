package com.medicalcert.app.utils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInitializer {

    private DatabaseInitializer() {
    }

    public static void initialize() throws SQLException {
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS hospital (
                        hospital_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                        hospital_name VARCHAR(150) NOT NULL,
                        address VARCHAR(255) NOT NULL,
                        PRIMARY KEY (hospital_id),
                        UNIQUE KEY uk_hospital_name_address (hospital_name, address)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
                    """);

            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS doctor (
                        doctor_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                        name VARCHAR(120) NOT NULL,
                        password VARCHAR(255) NOT NULL,
                        specialization VARCHAR(120) NOT NULL,
                        hospital_id BIGINT UNSIGNED NOT NULL,
                        PRIMARY KEY (doctor_id),
                        KEY idx_doctor_hospital_id (hospital_id),
                        CONSTRAINT fk_doctor_hospital
                            FOREIGN KEY (hospital_id)
                            REFERENCES hospital (hospital_id)
                            ON UPDATE CASCADE
                            ON DELETE RESTRICT
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
                    """);

            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS patient (
                        patient_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                        name VARCHAR(120) NOT NULL,
                        password VARCHAR(255) NOT NULL,
                        age TINYINT UNSIGNED NOT NULL,
                        gender ENUM('Male','Female','Other') NOT NULL,
                        created_by_doctor_id BIGINT UNSIGNED NULL,
                        PRIMARY KEY (patient_id),
                        KEY idx_patient_created_by_doctor (created_by_doctor_id),
                        CONSTRAINT fk_patient_created_by_doctor
                            FOREIGN KEY (created_by_doctor_id)
                            REFERENCES doctor (doctor_id)
                            ON UPDATE CASCADE
                            ON DELETE SET NULL
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
                    """);

            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS medical_certificate (
                        certificate_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                        patient_id BIGINT UNSIGNED NOT NULL,
                        doctor_id BIGINT UNSIGNED NOT NULL,
                        issue_date DATE NOT NULL,
                        diagnosis TEXT NOT NULL,
                        leave_days SMALLINT UNSIGNED NOT NULL,
                        PRIMARY KEY (certificate_id),
                        KEY idx_certificate_patient_id (patient_id),
                        KEY idx_certificate_doctor_id (doctor_id),
                        KEY idx_certificate_issue_date (issue_date),
                        CONSTRAINT fk_certificate_patient
                            FOREIGN KEY (patient_id)
                            REFERENCES patient (patient_id)
                            ON UPDATE CASCADE
                            ON DELETE CASCADE,
                        CONSTRAINT fk_certificate_doctor
                            FOREIGN KEY (doctor_id)
                            REFERENCES doctor (doctor_id)
                            ON UPDATE CASCADE
                            ON DELETE RESTRICT
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
                    """);

                    ensureColumnExists(connection, "doctor", "password",
                        "ALTER TABLE doctor ADD COLUMN password VARCHAR(255) NOT NULL AFTER name");
                    ensureColumnExists(connection, "patient", "password",
                        "ALTER TABLE patient ADD COLUMN password VARCHAR(255) NOT NULL AFTER name");
                    ensureColumnExists(connection, "patient", "created_by_doctor_id",
                        "ALTER TABLE patient ADD COLUMN created_by_doctor_id BIGINT UNSIGNED NULL, "
                            + "ADD KEY idx_patient_created_by_doctor (created_by_doctor_id), "
                            + "ADD CONSTRAINT fk_patient_created_by_doctor FOREIGN KEY (created_by_doctor_id) "
                            + "REFERENCES doctor (doctor_id) ON UPDATE CASCADE ON DELETE SET NULL");

            seedDefaults(connection);
        }
    }

    private static void seedDefaults(Connection connection) throws SQLException {
        long hospitalCount = countRows(connection, "hospital");
        if (hospitalCount == 0) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("""
                        INSERT INTO hospital (hospital_id, hospital_name, address) VALUES
                        (1, 'City General Hospital', '12 Main Road, Hyderabad'),
                        (2, 'Green Valley Medical Center', '44 Park Street, Bangalore')
                        """);
            }
        }

        long doctorCount = countRows(connection, "doctor");
        if (doctorCount == 0) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("""
                        INSERT INTO doctor (doctor_id, name, password, specialization, hospital_id) VALUES
                        (1, 'Dr. Arjun Mehta', '123', 'General Physician', 1),
                        (2, 'Dr. Nisha Rao', '123', 'Orthopedics', 1),
                        (3, 'Dr. Karan Iyer', '123', 'Cardiology', 2)
                        """);
            }
        }

        hashPlainTextPasswords(connection, "doctor", "doctor_id");
        hashPlainTextPasswords(connection, "patient", "patient_id");

        long patientCount = countRows(connection, "patient");
        if (patientCount > 0) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE patient p "
                            + "JOIN ("
                            + "  SELECT mc.patient_id, SUBSTRING_INDEX(GROUP_CONCAT(mc.doctor_id ORDER BY mc.issue_date DESC, mc.certificate_id DESC), ',', 1) AS latest_doctor_id "
                            + "  FROM medical_certificate mc "
                            + "  GROUP BY mc.patient_id"
                            + ") latest ON latest.patient_id = p.patient_id "
                            + "SET p.created_by_doctor_id = CAST(latest.latest_doctor_id AS UNSIGNED) "
                            + "WHERE p.created_by_doctor_id IS NULL")) {
                statement.executeUpdate();
            }
        }
    }

    // Upgrades rows written before passwords were hashed (and the seed rows); a no-op once all are hashed.
    private static void hashPlainTextPasswords(Connection connection, String table, String idColumn) throws SQLException {
        try (Statement select = connection.createStatement();
             ResultSet rows = select.executeQuery(
                     "SELECT " + idColumn + ", password FROM " + table + " WHERE password NOT LIKE 'pbkdf2$%'");
             PreparedStatement update = connection.prepareStatement(
                     "UPDATE " + table + " SET password = ? WHERE " + idColumn + " = ?")) {
            while (rows.next()) {
                update.setString(1, PasswordHasher.hash(rows.getString("password")));
                update.setLong(2, rows.getLong(idColumn));
                update.addBatch();
            }
            update.executeBatch();
        }
    }

    private static void ensureColumnExists(Connection connection, String tableName, String columnName, String alterSql)
            throws SQLException {
        String sql = "SELECT COUNT(*) FROM information_schema.columns "
                + "WHERE table_schema = DATABASE() AND table_name = ? AND column_name = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tableName);
            statement.setString(2, columnName);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next() && resultSet.getInt(1) == 0) {
                    try (Statement alterStatement = connection.createStatement()) {
                        alterStatement.executeUpdate(alterSql);
                    }
                }
            }
        }
    }

    private static long countRows(Connection connection, String tableName) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM " + tableName)) {
            if (resultSet.next()) {
                return resultSet.getLong(1);
            }
            return 0L;
        }
    }
}
