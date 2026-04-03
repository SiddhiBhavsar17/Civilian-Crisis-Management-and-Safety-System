package com.crisis.model;

/**
 * Shelter/refuge location for civilians.
 */
public class Shelter {
    public enum Status { AVAILABLE, FULL, CLOSED }

    private int shelterId;
    private String name;
    private double locationLat;
    private double locationLng;
    private String address;
    private int capacity;
    private int currentOccupancy;
    private String contactPhone;
    private String contactEmail;
    private Status status;

    public Shelter() {}

    public int getShelterId() { return shelterId; }
    public void setShelterId(int shelterId) { this.shelterId = shelterId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getLocationLat() { return locationLat; }
    public void setLocationLat(double locationLat) { this.locationLat = locationLat; }

    public double getLocationLng() { return locationLng; }
    public void setLocationLng(double locationLng) { this.locationLng = locationLng; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public int getCurrentOccupancy() { return currentOccupancy; }
    public void setCurrentOccupancy(int currentOccupancy) { this.currentOccupancy = currentOccupancy; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public int getAvailableSpots() { return Math.max(0, capacity - currentOccupancy); }
}
