package models;

import enums.VehicleSize;

public class Vehicle {
    private String vehicleNumber;
    private VehicleSize size;
    private boolean isElectric;
    private boolean wantsCharging;

    public Vehicle(String vehicleNumber, VehicleSize size) {
        this.vehicleNumber = vehicleNumber;
        this.size = size;
        this.isElectric = false;
        this.wantsCharging = false;
    }

    public Vehicle(String vehicleNumber, VehicleSize size, boolean isElectric) {
        this.vehicleNumber = vehicleNumber;
        this.size = size;
        this.isElectric = isElectric;
        this.wantsCharging = false;
    }

    public Vehicle(String vehicleNumber, VehicleSize size, boolean isElectric, boolean wantsCharging) {
        this.vehicleNumber = vehicleNumber;
        this.size = size;
        this.isElectric = isElectric;
        this.wantsCharging = wantsCharging;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public VehicleSize getSize() {
        return size;
    }

    public boolean isElectric() {
        return isElectric;
    }

    public void setElectric(boolean electric) {
        isElectric = electric;
    }

    public boolean wantsCharging() {
        return wantsCharging;
    }

    public void setWantsCharging(boolean wantsCharging) {
        this.wantsCharging = wantsCharging;
    }
}
