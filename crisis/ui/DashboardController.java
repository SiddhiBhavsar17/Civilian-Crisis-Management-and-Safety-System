package com.crisis.ui;

import com.crisis.cep.CrisisEventProcessingEngine;
import com.crisis.model.*;
import com.crisis.service.*;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Main dashboard controller - Crisis Dashboard, Resource Locator, Emergency Communication.
 */
public class DashboardController {

    @FXML private Label userLabel;
    @FXML private VBox alertPanel;
    @FXML private TableView<CrisisEvent> eventsTable;
    @FXML private TableColumn<CrisisEvent, String> colEventType;
    @FXML private TableColumn<CrisisEvent, String> colSeverity;
    @FXML private TableColumn<CrisisEvent, String> colLocation;
    @FXML private TableColumn<CrisisEvent, String> colDescription;
    @FXML private TableColumn<CrisisEvent, String> colStatus;
    @FXML private TableColumn<CrisisEvent, String> colReported;
    @FXML private ListView<String> shelterList;
    @FXML private ListView<String> hospitalList;
    @FXML private ListView<String> foodCenterList;
    @FXML private ListView<String> contactList;
    @FXML private ListView<String> messageList;

    private AuthService authService;
    private CrisisEventProcessingEngine cepEngine;
    private CrisisEventService crisisEventService = new CrisisEventService();
    private AlertService alertService = new AlertService();
    private ResourceService resourceService = new ResourceService();
    private MessageService messageService = new MessageService();

    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final double DEFAULT_LAT = 31.7683;
    private static final double DEFAULT_LNG = 35.2137;

    public void setAuthService(AuthService authService) {
        this.authService = authService;
    }

    public void setCepEngine(CrisisEventProcessingEngine cepEngine) {
        this.cepEngine = cepEngine;
        if (cepEngine != null) {
            cepEngine.setOnAlertCallback(this::onNewAlert);
        }
    }

    public void initialize() {
        User user = authService.getCurrentUser();
        if (user != null) {
            userLabel.setText("Logged in: " + user.getFullName() + " (" + user.getUsername() + ")");
        }

        // Table columns
        colEventType.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getEventType().name()));
        colSeverity.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getSeverity().name()));
        colLocation.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getLocationName() != null ? c.getValue().getLocationName() : c.getValue().getLocationLat() + "," + c.getValue().getLocationLng()));
        colDescription.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getDescription() != null ? c.getValue().getDescription() : ""));
        colStatus.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getStatus().name()));
        colReported.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getReportedAt() != null ? c.getValue().getReportedAt().format(DF) : ""));

        refreshAlerts();
        refreshEvents();
        refreshResources();
        refreshContacts();
        refreshMessages();
    }

    private void onNewAlert(Alert alert) {
        Platform.runLater(() -> {
            refreshAlerts();
        });
    }

    @FXML
    private void refreshAlerts() {
        alertPanel.getChildren().clear();
        int userId = authService.getCurrentUser() != null ? authService.getCurrentUser().getUserId() : 0;
        List<Alert> alerts = userId > 0 ? alertService.getAlertsForUser(userId) : alertService.getAllAlerts();
        if (alerts.isEmpty()) {
            Label empty = new Label("No active alerts.");
            empty.setStyle("-fx-text-fill: #666;");
            alertPanel.getChildren().add(empty);
        } else {
            for (Alert a : alerts) {
                VBox card = new VBox(4);
                card.setStyle("-fx-padding: 10; -fx-background-color: " + (a.getSeverity() == Alert.Severity.CRITICAL ? "#2a0a0a" : "#1a0a0a") + "; -fx-border-color: " + (a.getSeverity() == Alert.Severity.CRITICAL ? "#ff4500" : "#8b2500") + "; -fx-border-radius: 4; -fx-background-radius: 4;");
                Label msg = new Label(a.getMessage());
                msg.setStyle("-fx-text-fill: " + (a.getSeverity() == Alert.Severity.CRITICAL ? "#ff6666" : "#ffaa66") + "; -fx-font-weight: bold; -fx-wrap-text: true;");
                Label time = new Label(a.getCreatedAt() != null ? a.getCreatedAt().format(DF) : "");
                time.setStyle("-fx-text-fill: #888; -fx-font-size: 11px;");
                card.getChildren().addAll(msg, time);
                alertPanel.getChildren().add(card);
            }
        }
    }

    @FXML
    private void refreshEvents() {
        eventsTable.setItems(FXCollections.observableArrayList(crisisEventService.getActiveEvents()));
    }

    @FXML
    private void refreshResources() {
        double lat = DEFAULT_LAT;
        double lng = DEFAULT_LNG;
        User u = authService.getCurrentUser();
        if (u != null && u.getLocationLat() != null && u.getLocationLng() != null) {
            lat = u.getLocationLat();
            lng = u.getLocationLng();
        }

        shelterList.getItems().clear();
        for (Shelter s : resourceService.getNearestShelters(lat, lng, 10)) {
            shelterList.getItems().add(String.format("%s | %s | Capacity: %d/%d | %s | %s", s.getName(), s.getAddress(), s.getCurrentOccupancy(), s.getCapacity(), s.getContactPhone(), s.getStatus()));
        }

        hospitalList.getItems().clear();
        for (Hospital h : resourceService.getNearestHospitals(lat, lng, 10)) {
            hospitalList.getItems().add(String.format("%s | %s | Beds: %d | %s", h.getName(), h.getAddress(), h.getBedsAvailable(), h.getEmergencyLine()));
        }

        foodCenterList.getItems().clear();
        for (FoodSupplyCenter f : resourceService.getNearestFoodCenters(lat, lng, 10)) {
            foodCenterList.getItems().add(String.format("%s | %s | Supplies: %s | %s", f.getName(), f.getAddress(), f.isSuppliesAvailable() ? "Yes" : "No", f.getOperatingHours()));
        }
    }

    @FXML
    private void refreshContacts() {
        contactList.getItems().clear();
        User u = authService.getCurrentUser();
        if (u == null) return;
        for (EmergencyContact c : messageService.getContactsForUser(u.getUserId())) {
            contactList.getItems().add(c.getContactName() + " | " + c.getPhone() + (c.isPrimary() ? " (Primary)" : ""));
        }
    }

    @FXML
    private void refreshMessages() {
        messageList.getItems().clear();
        User u = authService.getCurrentUser();
        if (u == null) return;
        for (Message m : messageService.getMessagesByUser(u.getUserId())) {
            messageList.getItems().add(String.format("[%s] %s - %s", m.getSentAt() != null ? m.getSentAt().format(DF) : "", m.getMessageType(), m.getContent() != null ? m.getContent() : ""));
        }
    }

    @FXML
    private void showAddCrisisDialog() {
        Dialog<CrisisEvent> dialog = new Dialog<>();
        dialog.setTitle("Add Crisis Event");
        dialog.setHeaderText("Report a new crisis event");

        VBox content = new VBox(10);
        ComboBox<String> typeCombo = new ComboBox<>(FXCollections.observableArrayList("AIRSTRIKE", "MISSILE_ATTACK", "EXPLOSION", "DISASTER", "CONFLICT", "OTHER"));
        typeCombo.setPromptText("Event Type");
        ComboBox<String> severityCombo = new ComboBox<>(FXCollections.observableArrayList("LOW", "MEDIUM", "HIGH", "CRITICAL"));
        severityCombo.setPromptText("Severity");
        TextField locationName = new TextField();
        locationName.setPromptText("Location Name");
        TextField latField = new TextField("31.7683");
        latField.setPromptText("Latitude");
        TextField lngField = new TextField("35.2137");
        lngField.setPromptText("Longitude");
        TextField descField = new TextField();
        descField.setPromptText("Description");
        TextField radiusField = new TextField("1.0");
        radiusField.setPromptText("Affected Radius (km)");
        content.getChildren().addAll(
                new Label("Event Type:"), typeCombo,
                new Label("Severity:"), severityCombo,
                new Label("Location Name:"), locationName,
                new Label("Latitude:"), latField,
                new Label("Longitude:"), lngField,
                new Label("Description:"), descField,
                new Label("Affected Radius (km):"), radiusField
        );
        content.setStyle("-fx-padding: 15;");
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            CrisisEvent e = new CrisisEvent();
            e.setEventType(CrisisEvent.EventType.valueOf(typeCombo.getValue() != null ? typeCombo.getValue() : "OTHER"));
            e.setSeverity(CrisisEvent.Severity.valueOf(severityCombo.getValue() != null ? severityCombo.getValue() : "MEDIUM"));
            e.setLocationName(locationName.getText());
            e.setDescription(descField.getText());
            try {
                e.setLocationLat(Double.parseDouble(latField.getText()));
                e.setLocationLng(Double.parseDouble(lngField.getText()));
                e.setAffectedRadiusKm(Double.parseDouble(radiusField.getText()));
            } catch (NumberFormatException ex) {
                return null;
            }
            return e;
        });

        Optional<CrisisEvent> result = dialog.showAndWait();
        result.ifPresent(ev -> {
            if (crisisEventService.addCrisisEvent(ev)) {
                refreshEvents();
                new Alert(Alert.AlertType.INFORMATION, "Crisis event added. CEP Engine will process it.").show();
            }
        });
    }

    @FXML
    private void showAddContactDialog() {
        Dialog<EmergencyContact> dialog = new Dialog<>();
        dialog.setTitle("Add Emergency Contact");

        VBox content = new VBox(10);
        TextField nameField = new TextField();
        nameField.setPromptText("Contact Name");
        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");
        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        TextField relField = new TextField();
        relField.setPromptText("Relationship");
        CheckBox primaryCheck = new CheckBox("Primary Contact");
        content.getChildren().addAll(
                new Label("Name:"), nameField,
                new Label("Phone:"), phoneField,
                new Label("Email:"), emailField,
                new Label("Relationship:"), relField,
                primaryCheck
        );
        content.setStyle("-fx-padding: 15;");
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            EmergencyContact c = new EmergencyContact();
            c.setUserId(authService.getCurrentUser().getUserId());
            c.setContactName(nameField.getText());
            c.setPhone(phoneField.getText());
            c.setEmail(emailField.getText());
            c.setRelationship(relField.getText());
            c.setPrimary(primaryCheck.isSelected());
            return c;
        });

        Optional<EmergencyContact> result = dialog.showAndWait();
        result.ifPresent(contact -> {
            if (messageService.addContact(contact)) {
                refreshContacts();
            }
        });
    }

    @FXML
    private void sendIAmSafe() {
        sendQuickMessage(Message.MessageType.I_AM_SAFE, "I am safe.");
    }

    @FXML
    private void sendNeedHelp() {
        sendQuickMessage(Message.MessageType.NEED_HELP, "I need help.");
    }

    @FXML
    private void sendSOS() {
        sendQuickMessage(Message.MessageType.SOS, "SOS - Emergency!");
    }

    private void sendQuickMessage(Message.MessageType type, String content) {
        User u = authService.getCurrentUser();
        if (u == null) return;
        Message m = new Message();
        m.setSenderId(u.getUserId());
        m.setMessageType(type);
        m.setContent(content);
        if (messageService.sendMessage(m)) {
            refreshMessages();
            new Alert(Alert.AlertType.INFORMATION, "Message sent: " + type).show();
        }
    }

    @FXML
    private void handleLogout() {
        authService.logout();
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            javafx.scene.Parent root = loader.load();
            com.crisis.ui.LoginController lc = loader.getController();
            lc.setCepEngine(cepEngine);
            javafx.stage.Stage stage = (javafx.stage.Stage) userLabel.getScene().getWindow();
            javafx.scene.Scene scene = new javafx.scene.Scene(root, 900, 600);
            scene.getStylesheets().add(getClass().getResource("/styles/crisis-theme.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Civilian Crisis Management System - Login");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
