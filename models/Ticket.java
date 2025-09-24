package models;

import java.util.Date;

public class Ticket {
    private static int COUNTER = 0;
    private int ticketId;
    private Vehicle vehicle;
    private ParkingSpot spot;
    private Date entryTime;
    private boolean isUsingCharging;

    public Ticket(Vehicle vehicle, ParkingSpot spot) {
        this.ticketId = COUNTER++;
        this.vehicle = vehicle;
        this.spot = spot;
        this.entryTime = new Date();
        // Set charging flag based on vehicle preference and spot capability
        this.isUsingCharging = vehicle.isElectric() && 
                               vehicle.wantsCharging() && 
                               spot.hasChargingPoint();
    }

    public int getTicketId() { return ticketId; }
    public Vehicle getVehicle() { return vehicle; }
    public ParkingSpot getSpot() { return spot; }
    public Date getEntryTime() { return entryTime; }
    public boolean isUsingCharging() { return isUsingCharging; }
}
