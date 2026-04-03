package com.crisis.cep;

import com.crisis.dao.*;
import com.crisis.model.Alert;
import com.crisis.model.CrisisEvent;
import com.crisis.model.Shelter;
import com.crisis.model.User;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Crisis Event Processing Engine (CEP Concept)
 *
 * Continuously monitors crisis events and applies event rules to trigger alerts.
 *
 * Event Rules Implemented:
 * Rule 1: If event severity = HIGH/CRITICAL -> Trigger Emergency Alert
 * Rule 2: If event location matches user location -> Display Immediate Danger Warning
 * Rule 3: If shelter capacity reached -> Recommend alternative shelter
 * Rule 4: If multiple crisis events occur in same region -> Trigger Critical Zone Alert
 */
public class CrisisEventProcessingEngine {

    private static final double DANGER_RADIUS_KM = 5.0;
    private static final double CRITICAL_ZONE_RADIUS_KM = 10.0;
    private static final int CRITICAL_ZONE_EVENT_THRESHOLD = 2;

    private final CrisisEventDao crisisEventDao = new CrisisEventDao();
    private final AlertDao alertDao = new AlertDao();
    private final ShelterDao shelterDao = new ShelterDao();
    private final UserDao userDao = new UserDao();

    private ScheduledExecutorService scheduler;
    private Consumer<Alert> onAlertCallback;

    public void start() {
        if (scheduler != null) return;
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(this::processEvents, 0, 3, TimeUnit.SECONDS);
    }

    public void stop() {
        if (scheduler != null) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
            scheduler = null;
        }
    }

    public void setOnAlertCallback(Consumer<Alert> callback) {
        this.onAlertCallback = callback;
    }

    private void processEvents() {
        try {
            List<CrisisEvent> activeEvents = crisisEventDao.findActive();
            List<User> users = getAllUsersWithLocation();

            for (CrisisEvent event : activeEvents) {
                applyRule1(event);           // Severity -> Emergency Alert
                applyRule2(event, users);    // User location match -> Danger Warning
                applyRule4(event, activeEvents); // Multiple events in region -> Critical Zone
            }

            applyRule3(); // Shelter full -> Alternative shelter alert
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Rule 1: If event severity = HIGH or CRITICAL -> Trigger Emergency Alert
     */
    private void applyRule1(CrisisEvent event) {
        if (event.getSeverity() == CrisisEvent.Severity.HIGH || event.getSeverity() == CrisisEvent.Severity.CRITICAL) {
            Alert alert = new Alert();
            alert.setEventId(event.getEventId());
            alert.setAlertType(Alert.AlertType.EMERGENCY);
            alert.setMessage(String.format("EMERGENCY: %s in %s - Severity: %s. Seek shelter immediately!",
                    event.getEventType(), event.getLocationName() != null ? event.getLocationName() : "your area",
                    event.getSeverity()));
            alert.setSeverity(mapSeverity(event.getSeverity()));
            if (!alertAlreadyExists(alert)) {
                alertDao.create(alert);
                notifyAlert(alert);
            }
        }
    }

    /**
     * Rule 2: If event location matches user location -> Display Immediate Danger Warning
     */
    private void applyRule2(CrisisEvent event, List<User> users) {
        for (User user : users) {
            if (user.getLocationLat() == null || user.getLocationLng() == null) continue;
            double dist = haversineKm(event.getLocationLat(), event.getLocationLng(),
                    user.getLocationLat(), user.getLocationLng());
            if (dist <= event.getAffectedRadiusKm() + DANGER_RADIUS_KM) {
                Alert alert = new Alert();
                alert.setEventId(event.getEventId());
                alert.setUserId(user.getUserId());
                alert.setAlertType(Alert.AlertType.DANGER_ZONE);
                alert.setMessage(String.format("IMMEDIATE DANGER: Crisis event (%.1f km from you). Evacuate now!",
                        dist));
                alert.setSeverity(Alert.Severity.CRITICAL);
                if (!alertAlreadyExists(alert)) {
                    alertDao.create(alert);
                    notifyAlert(alert);
                }
            }
        }
    }

    /**
     * Rule 3: If shelter capacity reached -> Recommend alternative shelter
     */
    private void applyRule3() {
        List<Shelter> fullShelters = shelterDao.findFull();
        List<Shelter> available = shelterDao.findAvailable();
        if (!fullShelters.isEmpty() && !available.isEmpty()) {
            for (Shelter full : fullShelters) {
                Alert alert = new Alert();
                alert.setAlertType(Alert.AlertType.SHELTER_FULL);
                alert.setMessage(String.format("Shelter '%s' is at full capacity. Alternative shelters available - check Resource Locator.",
                        full.getName()));
                alert.setSeverity(Alert.Severity.MEDIUM);
                if (!alertAlreadyExists(alert)) {
                    alertDao.create(alert);
                    notifyAlert(alert);
                }
            }
        }
    }

    /**
     * Rule 4: If multiple crisis events in same region -> Trigger Critical Zone Alert
     */
    private void applyRule4(CrisisEvent event, List<CrisisEvent> activeEvents) {
        int count = crisisEventDao.countActiveInRegion(event.getLocationLat(), event.getLocationLng(), CRITICAL_ZONE_RADIUS_KM);
        if (count >= CRITICAL_ZONE_EVENT_THRESHOLD) {
            Alert alert = new Alert();
            alert.setEventId(event.getEventId());
            alert.setAlertType(Alert.AlertType.CRITICAL_ZONE);
            alert.setMessage(String.format("CRITICAL ZONE: %d crisis events in %s. Avoid the area - seek shelter elsewhere!",
                    count, event.getLocationName() != null ? event.getLocationName() : "this region"));
            alert.setSeverity(Alert.Severity.CRITICAL);
            if (!alertAlreadyExists(alert)) {
                alertDao.create(alert);
                notifyAlert(alert);
            }
        }
    }

    private List<User> getAllUsersWithLocation() {
        return userDao.findAll().stream()
                .filter(u -> u.getLocationLat() != null && u.getLocationLng() != null)
                .toList();
    }

    private boolean alertAlreadyExists(Alert alert) {
        // Simplified check - in production use event_id + user_id + type + recent timestamp
        return false;
    }

    private Alert.Severity mapSeverity(CrisisEvent.Severity s) {
        return switch (s) {
            case CRITICAL -> Alert.Severity.CRITICAL;
            case HIGH -> Alert.Severity.HIGH;
            case MEDIUM -> Alert.Severity.MEDIUM;
            case LOW -> Alert.Severity.LOW;
        };
    }

    private double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    private void notifyAlert(Alert alert) {
        if (onAlertCallback != null) {
            try {
                onAlertCallback.accept(alert);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
