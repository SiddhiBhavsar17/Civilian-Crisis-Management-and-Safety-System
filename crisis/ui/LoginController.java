package com.crisis.ui;

import com.crisis.cep.CrisisEventProcessingEngine;
import com.crisis.model.User;
import com.crisis.service.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;
import java.util.Optional;

/**
 * Controller for login and registration screen.
 */
public class LoginController {

    @FXML private TextField loginUsername;
    @FXML private PasswordField loginPassword;
    @FXML private Label loginError;

    @FXML private TextField regFullName;
    @FXML private TextField regUsername;
    @FXML private PasswordField regPassword;
    @FXML private TextField regEmail;
    @FXML private TextField regPhone;
    @FXML private TextField regLat;
    @FXML private TextField regLng;
    @FXML private Label regError;

    private AuthService authService = new AuthService();
    private CrisisEventProcessingEngine cepEngine;

    public void setCepEngine(CrisisEventProcessingEngine cepEngine) {
        this.cepEngine = cepEngine;
    }

    @FXML
    private void handleLogin() {
        loginError.setVisible(false);
        String username = loginUsername.getText() != null ? loginUsername.getText().trim() : "";
        String password = loginPassword.getText() != null ? loginPassword.getText() : "";

        if (username.isEmpty() || password.isEmpty()) {
            loginError.setText("Please enter username and password.");
            loginError.setVisible(true);
            return;
        }

        Optional<User> user = authService.login(username, password);
        if (user.isPresent()) {
            authService.setCurrentUser(user.get());
            openDashboard();
        } else {
            loginError.setText("Invalid username or password. Try: john_doe / test123");
            loginError.setVisible(true);
        }
    }

    @FXML
    private void handleRegister() {
        regError.setVisible(false);
        String fullName = regFullName.getText() != null ? regFullName.getText().trim() : "";
        String username = regUsername.getText() != null ? regUsername.getText().trim() : "";
        String password = regPassword.getText() != null ? regPassword.getText() : "";

        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            regError.setText("Full name, username, and password are required.");
            regError.setVisible(true);
            return;
        }

        Double lat = parseDouble(regLat.getText());
        Double lng = parseDouble(regLng.getText());

        if (authService.register(username, password, fullName, regEmail.getText(), regPhone.getText())) {
            User user = authService.login(username, password).orElse(null);
            if (user != null) {
                if (lat != null) user.setLocationLat(lat);
                if (lng != null) user.setLocationLng(lng);
                authService.setCurrentUser(user);
                openDashboard();
            }
        } else {
            regError.setText("Registration failed. Username may already exist.");
            regError.setVisible(true);
        }
    }

    private void openDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(getClass().getResource("/fxml/dashboard.fxml")));
            Parent root = loader.load();
            DashboardController dc = loader.getController();
            dc.setAuthService(authService);
            dc.setCepEngine(cepEngine);
            dc.initialize();

            Stage stage = (Stage) loginUsername.getScene().getWindow();
            Scene scene = new Scene(root, 1200, 750);
            scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/styles/crisis-theme.css")).toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Crisis Management Dashboard");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private Double parseDouble(String s) {
        if (s == null || s.trim().isEmpty()) return null;
        try {
            return Double.parseDouble(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
