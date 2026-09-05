package com.medicalcert.app.utils;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import io.github.cdimascio.dotenv.Dotenv;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Singleton utility for creating JDBC connections using environment-based configuration.
 */
public final class DatabaseConnection {

    private static volatile DatabaseConnection instance;

    private final HikariDataSource dataSource;

    private DatabaseConnection() {
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMalformed()
                .ignoreIfMissing()
                .load();

        String dbUrl = getRequiredEnv(dotenv, "DB_URL");
        String dbUser = getRequiredEnv(dotenv, "DB_USER");
        String dbPassword = getRequiredEnv(dotenv, "DB_PASSWORD");

        if (!dbUrl.startsWith("jdbc:mysql://")) {
            throw new IllegalStateException("Invalid DB_URL format. Expected: jdbc:mysql://<host>:<port>/<database_name>");
        }

        HikariConfig config = new HikariConfig();
        config.setDriverClassName("com.mysql.cj.jdbc.Driver");
        config.setJdbcUrl(dbUrl);
        config.setUsername(dbUser);
        config.setPassword(dbPassword);
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setPoolName("MedicalCertPool");
        config.setConnectionTimeout(10000);
        config.setValidationTimeout(5000);
        config.setIdleTimeout(120000);
        config.setMaxLifetime(600000);

        this.dataSource = new HikariDataSource(config);
    }

    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        try {
            return dataSource.getConnection();
        } catch (SQLException exception) {
            throw new SQLException("Failed to connect to database using DB_URL from .env. "
                    + "Verify DB_URL, DB_USER, DB_PASSWORD and network access.", exception);
        }
    }

    public static void closePool() {
        if (instance != null && instance.dataSource != null && !instance.dataSource.isClosed()) {
            instance.dataSource.close();
        }
    }

    private String getRequiredEnv(Dotenv dotenv, String key) {
        String value = dotenv.get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required environment variable in .env: " + key);
        }
        return value.trim();
    }
}
