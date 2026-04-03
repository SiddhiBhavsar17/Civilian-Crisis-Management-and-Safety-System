package com.crisis.service;

import com.crisis.dao.CrisisEventDao;
import com.crisis.model.CrisisEvent;

import java.util.List;

/**
 * Service for crisis event management.
 */
public class CrisisEventService {
    private final CrisisEventDao crisisEventDao = new CrisisEventDao();

    public List<CrisisEvent> getAllEvents() {
        return crisisEventDao.findAll();
    }

    public List<CrisisEvent> getActiveEvents() {
        return crisisEventDao.findActive();
    }

    public List<CrisisEvent> getEventsBySeverity(CrisisEvent.Severity severity) {
        return crisisEventDao.findBySeverity(severity);
    }

    public boolean addCrisisEvent(CrisisEvent event) {
        if (event.getStatus() == null) event.setStatus(CrisisEvent.Status.ACTIVE);
        return crisisEventDao.create(event);
    }

    public boolean resolveEvent(int eventId) {
        return crisisEventDao.updateStatus(eventId, CrisisEvent.Status.RESOLVED);
    }
}
