package com.crisis.model;

/**
 * Food supply center resource.
 */
public class FoodSupplyCenter {
    public enum Status { OPEN, CLOSED, LIMITED }

    private int centerId;
    private String name;
    private double locationLat;
    private double locationLng;
    private String address;
    private String contactPhone;
    private boolean suppliesAvailable;
    private String operatingHours;
    private Status status;

    public int getCenterId() { return centerId; }
    public void setCenterId(int centerId) { this.centerId = centerId; }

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

    public boolean isSuppliesAvailable() { return suppliesAvailable; }
    public void setSuppliesAvailable(boolean suppliesAvailable) { this.suppliesAvailable = suppliesAvailable; }

    public String getOperatingHours() { return operatingHours; }
    public void setOperatingHours(String operatingHours) { this.operatingHours = operatingHours; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
