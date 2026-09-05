package com.medicalcert.app.dao;

import com.medicalcert.app.utils.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DoctorDAO {

    private static final String AUTH_SQL =
            "SELECT doctor_id FROM doctor WHERE doctor_id = ? AND password = ?";

    public boolean authenticateDoctor(long doctorId, String password) throws SQLException {
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(AUTH_SQL)) {

            statement.setLong(1, doctorId);
            statement.setString(2, password);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException exception) {
            if (exception.getErrorCode() == 1146) {
                throw new SQLException("Required table is missing in schema '" + getSafeCatalog() + "': doctor", exception);
            }
            throw new SQLException("Doctor authentication failed due to a database error.", exception);
        }
    }

    private String getSafeCatalog() {
        try (Connection connection = DatabaseConnection.getInstance().getConnection()) {
            String catalog = connection.getCatalog();
            return catalog == null || catalog.isBlank() ? "unknown" : catalog;
        } catch (SQLException ignored) {
            return "unknown";
        }
    }
}
