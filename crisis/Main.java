package com.crisis;

import com.crisis.cep.CrisisEventProcessingEngine;
import com.crisis.service.AlertService;
import com.crisis.service.CrisisEventService;
import com.crisis.ui.LoginController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

/**
 * Main entry point for the Civilian Crisis Management and Safety System.
 * Launches the JavaFX application and initializes the CEP Engine.
 */
public class Main extends Application {

    private static CrisisEventProcessingEngine cepEngine;

    @Override
    public void start(Stage primaryStage) throws IOException {
        // Initialize CEP Engine (runs in background)
        cepEngine = new CrisisEventProcessingEngine();
        cepEngine.start();

        FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/fxml/login.fxml")));
        Parent root = loader.load();
        LoginController loginController = loader.getController();
        loginController.setCepEngine(cepEngine);

        Scene scene = new Scene(root, 900, 600);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/styles/crisis-theme.css")).toExternalForm());

        primaryStage.setTitle("Civilian Crisis Management System - Login");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.show();
    }

    @Override
    public void stop() {
        if (cepEngine != null) {
            cepEngine.stop();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
