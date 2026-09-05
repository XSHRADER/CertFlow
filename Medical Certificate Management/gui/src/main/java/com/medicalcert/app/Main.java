package com.medicalcert.app;

import com.medicalcert.app.utils.DatabaseInitializer;
import com.medicalcert.app.utils.AsyncExecutor;
import com.medicalcert.app.utils.DatabaseConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
        try {
            DatabaseInitializer.initialize();
        } catch (SQLException exception) {
            showStartupError("Database initialization failed", exception.getMessage());
            return;
        }

        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/Welcome.fxml"));
        Scene scene = new Scene(loader.load(), 560, 420);

        primaryStage.setTitle("Medical Certificate Management System");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(1100);
        primaryStage.setMinHeight(720);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void stop() {
        DatabaseConnection.closePool();
        AsyncExecutor.shutdown();
    }

    private void showStartupError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
