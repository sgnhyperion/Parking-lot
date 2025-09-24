package models;

import strategies.SlotAllocationStrategy;
import java.util.ArrayList;
import java.util.List;

public class ParkingLot {
    private int lotId;
    private List<ParkingSpot> spots;
    private SlotAllocationStrategy allocationStrategy;
    private List<EntryGate> entryGates = new ArrayList<>();
    private List<ExitGate> exitGates = new ArrayList<>();
    private int totalFloors; 

    public ParkingLot(int lotId, List<ParkingSpot> spots, SlotAllocationStrategy strategy, int totalFloors) {
        this.lotId = lotId;
        this.spots = spots;
        this.allocationStrategy = strategy;
        this.totalFloors = totalFloors;
    }

    public synchronized ParkingSpot getAvailableSpot(Vehicle vehicle, int entryGateId) {
        return allocationStrategy.findSpot(spots, vehicle, entryGateId);
    }
    
    public List<ParkingSpot> getSpots() { return spots; }
    public int getTotalFloors() { return totalFloors; }

    public void addEntryGate(EntryGate gate) { entryGates.add(gate); }
    public void addExitGate(ExitGate gate) { exitGates.add(gate); }

    public List<EntryGate> getEntryGates() { return entryGates; }
    public List<ExitGate> getExitGates() { return exitGates; }
}
