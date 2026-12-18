package com.medicalcert.app.dao;

import com.medicalcert.app.utils.DatabaseConnection;
import com.medicalcert.app.utils.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DoctorDAO {

    private static final String AUTH_SQL =
            "SELECT password FROM doctor WHERE doctor_id = ?";

    public boolean authenticateDoctor(long doctorId, String password) throws SQLException {
        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(AUTH_SQL)) {

            statement.setLong(1, doctorId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && PasswordHasher.verify(password, resultSet.getString("password"));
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
