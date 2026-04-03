package com.crisis.model;

import java.time.LocalDateTime;

/**
 * Alert entity - triggered by CEP rules or manual insertion.
 */
public class Alert {
    public enum AlertType { EMERGENCY, DANGER_ZONE, CRITICAL_ZONE, SHELTER_FULL, GENERAL }
    public enum Severity { LOW, MEDIUM, HIGH, CRITICAL }

    private int alertId;
    private Integer eventId;
    private Integer userId;
    private AlertType alertType;
    private String message;
    private Severity severity;
    private boolean acknowledged;
    private LocalDateTime createdAt;

    public Alert() {}

    public int getAlertId() { return alertId; }
    public void setAlertId(int alertId) { this.alertId = alertId; }

    public Integer getEventId() { return eventId; }
    public void setEventId(Integer eventId) { this.eventId = eventId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public AlertType getAlertType() { return alertType; }
    public void setAlertType(AlertType alertType) { this.alertType = alertType; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Severity getSeverity() { return severity; }
    public void setSeverity(Severity severity) { this.severity = severity; }

    public boolean isAcknowledged() { return acknowledged; }
    public void setAcknowledged(boolean acknowledged) { this.acknowledged = acknowledged; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
