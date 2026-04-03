package com.crisis.service;

import com.crisis.dao.AlertDao;
import com.crisis.model.Alert;

import java.util.List;

/**
 * Service for alert management.
 */
public class AlertService {
    private final AlertDao alertDao = new AlertDao();

    public List<Alert> getAllAlerts() {
        return alertDao.findAll();
    }

    public List<Alert> getAlertsForUser(int userId) {
        return alertDao.findByUserId(userId);
    }

    public List<Alert> getUnacknowledgedAlerts(int userId) {
        return alertDao.findUnacknowledged(userId);
    }

    public boolean acknowledgeAlert(int alertId) {
        return alertDao.acknowledge(alertId);
    }
}
