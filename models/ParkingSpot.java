package models;

import enums.SpotType;
import strategies.NearestSlotStrategy;

public class ParkingSpot {
    private final int id;
    private final SpotType type;
    private boolean isAvailable;
    private Vehicle currentVehicle;
    private boolean hasChargingPoint;
    private NearestSlotStrategy strategy;

    public ParkingSpot(int id, SpotType type, boolean hasChargingPoint) {
        this.id = id;
        this.type = type;
        this.hasChargingPoint = hasChargingPoint;
        this.isAvailable = true;
    }

    public synchronized boolean park(Vehicle vehicle) {
        if (!isAvailable) return false;
        currentVehicle = vehicle;
        isAvailable = false;
        return true;
    }

    public synchronized void vacate() {
        currentVehicle = null;
        isAvailable = true;
        
        if (strategy != null) {
            strategy.onSpotVacated(this);
        }
    }

    public synchronized boolean isAvailable() {
        return isAvailable;
    }

    public SpotType getType() {
        return type;
    }

    public boolean hasChargingPoint() {
        return hasChargingPoint;
    }

    public Vehicle getCurrentVehicle() {
        return currentVehicle;
    }

    public int getId() {
        return id;
    }
    
    public void setStrategy(NearestSlotStrategy strategy) {
        this.strategy = strategy;
    }
    
    @Override
    public String toString() {
        return String.format("Spot %d (%s, %s)", 
                           id, type, isAvailable ? "Available" : "Occupied");
    }
}
