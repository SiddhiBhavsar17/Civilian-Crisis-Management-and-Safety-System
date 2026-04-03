package com.crisis.model;

/**
 * Hospital resource for medical emergencies.
 */
public class Hospital {
    public enum Status { OPERATIONAL, OVERLOADED, CLOSED }

    private int hospitalId;
    private String name;
    private double locationLat;
    private double locationLng;
    private String address;
    private String contactPhone;
    private String emergencyLine;
    private int bedsAvailable;
    private Status status;

    public Hospital() {}

    public int getHospitalId() { return hospitalId; }
    public void setHospitalId(int hospitalId) { this.hospitalId = hospitalId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getLocationLat() { return locationLat; }
    public void setLocationLat(double locationLat) { this.locationLat = locationLat; }

    public double getLocationLng() { return locationLng; }
    public void setLocationLng(double locationLng) { this.locationLng = locationLng; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public String getEmergencyLine() { return emergencyLine; }
    public void setEmergencyLine(String emergencyLine) { this.emergencyLine = emergencyLine; }

    public int getBedsAvailable() { return bedsAvailable; }
    public void setBedsAvailable(int bedsAvailable) { this.bedsAvailable = bedsAvailable; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
