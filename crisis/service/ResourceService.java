package com.crisis.service;

import com.crisis.dao.HospitalDao;
import com.crisis.dao.ShelterDao;
import com.crisis.dao.FoodSupplyCenterDao;
import com.crisis.model.FoodSupplyCenter;
import com.crisis.model.Hospital;
import com.crisis.model.Shelter;

import java.util.List;

/**
 * Service for refuge and resource locator.
 */
public class ResourceService {
    private final ShelterDao shelterDao = new ShelterDao();
    private final HospitalDao hospitalDao = new HospitalDao();
    private final FoodSupplyCenterDao foodCenterDao = new FoodSupplyCenterDao();

    public List<Shelter> getAllShelters() {
        return shelterDao.findAll();
    }

    public List<Shelter> getAvailableShelters() {
        return shelterDao.findAvailable();
    }

    public List<Shelter> getNearestShelters(double lat, double lng, int limit) {
        return shelterDao.findNearby(lat, lng, limit);
    }

    public List<Hospital> getAllHospitals() {
        return hospitalDao.findAll();
    }

    public List<Hospital> getNearestHospitals(double lat, double lng, int limit) {
        return hospitalDao.findNearby(lat, lng, limit);
    }

    public List<FoodSupplyCenter> getAllFoodCenters() {
        return foodCenterDao.findAll();
    }

    public List<FoodSupplyCenter> getNearestFoodCenters(double lat, double lng, int limit) {
        return foodCenterDao.findNearby(lat, lng, limit);
    }
}
