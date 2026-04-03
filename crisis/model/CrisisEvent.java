package com.crisis.model;

import java.time.LocalDateTime;

/**
 * Crisis event entity - airstrikes, missiles, explosions, disasters.
 */
public class CrisisEvent {
    public enum EventType { AIRSTRIKE, MISSILE_ATTACK, EXPLOSION, DISASTER, CONFLICT, OTHER }
    public enum Severity { LOW, MEDIUM, HIGH, CRITICAL }
    public enum Status { ACTIVE, RESOLVED, MONITORING }

    private int eventId;
    private EventType eventType;
    private Severity severity;
    private double locationLat;
    private double locationLng;
    private String locationName;
    private String description;
    private double affectedRadiusKm;
    private Status status;
    private LocalDateTime reportedAt;
    private LocalDateTime resolvedAt;

    public CrisisEvent() {}

    public int getEventId() { return eventId; }
    public void setEventId(int eventId) { this.eventId = eventId; }

    public EventType getEventType() { return eventType; }
    public void setEventType(EventType eventType) { this.eventType = eventType; }

    public Severity getSeverity() { return severity; }
    public void setSeverity(Severity severity) { this.severity = severity; }

    public double getLocationLat() { return locationLat; }
    public void setLocationLat(double locationLat) { this.locationLat = locationLat; }

    public double getLocationLng() { return locationLng; }
    public void setLocationLng(double locationLng) { this.locationLng = locationLng; }

    public String getLocationName() { return locationName; }
    public void setLocationName(String locationName) { this.locationName = locationName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getAffectedRadiusKm() { return affectedRadiusKm; }
    public void setAffectedRadiusKm(double affectedRadiusKm) { this.affectedRadiusKm = affectedRadiusKm; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public LocalDateTime getReportedAt() { return reportedAt; }
    public void setReportedAt(LocalDateTime reportedAt) { this.reportedAt = reportedAt; }

    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }
}
