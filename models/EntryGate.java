package models;

// import models.ParkingLot;
// import models.ParkingSpot;
// import models.Ticket;
// import models.Vehicle;

public class EntryGate {
    private int gateId;
    private ParkingLot lot;

    public EntryGate(int gateId, ParkingLot lot) {
        this.gateId = gateId;
        this.lot = lot;
    }

    public Ticket generateTicket(Vehicle vehicle) {
        ParkingSpot spot = lot.getAvailableSpot(vehicle, gateId);
        if (spot == null) {
            System.out.println("🚫 No available spot for vehicle: " + vehicle.getVehicleNumber());
            return null;
        }
        if (spot.park(vehicle)) {
            return new Ticket(vehicle, spot);
        } else {
            System.out.println("🚫 Spot was just taken! Try again.");
            return null;
        }
    }
    
    public int getGateId() {
        return gateId;
    }
}
