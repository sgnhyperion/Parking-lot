package strategies;

import enums.SpotType;
import enums.VehicleSize;
import models.ParkingSpot;
import models.Vehicle;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.TreeSet;

public class NearestSlotStrategy implements SlotAllocationStrategy {
    private Map<Integer, TreeSet<DistanceSlotPair>> gateToSlotBST;
    private List<ParkingSpot> allSpots;
    private boolean isInitialized = false;
    
    public NearestSlotStrategy() {
        this.gateToSlotBST = new HashMap<>();
    }
    
    public void initialize(List<ParkingSpot> spots, int numberOfEntryGates) {
        if (isInitialized) return;
        
        this.allSpots = spots;
        
        for (int gateId = 1; gateId <= numberOfEntryGates; gateId++) {
            TreeSet<DistanceSlotPair> gateSlots = new TreeSet<>();
            
            for (ParkingSpot spot : spots) {
                double distance = calculateDistanceFromGate(spot.getId(), gateId);
                DistanceSlotPair pair = new DistanceSlotPair(distance, spot.getId());
                gateSlots.add(pair);
            }
            
            gateToSlotBST.put(gateId, gateSlots);
        }
        
        isInitialized = true;
        System.out.println("✅ Initialized NearestSlotStrategy with " + numberOfEntryGates + " entry gates");
        for (int gateId = 1; gateId <= numberOfEntryGates; gateId++) {
            System.out.println("   Gate " + gateId + ": " + gateToSlotBST.get(gateId).size() + " available slots");
        }
    }
    
    @Override
    public ParkingSpot findSpot(List<ParkingSpot> spots, Vehicle vehicle, int entryGateId) {
        if (!isInitialized) {
            initialize(spots, 2);
        }
        
        TreeSet<DistanceSlotPair> gateBST = gateToSlotBST.get(entryGateId);
        
        boolean needsCharging = vehicle.isElectric() && vehicle.wantsCharging();
        
        if (needsCharging) {
            for (DistanceSlotPair pair : gateBST) {
                ParkingSpot spot = findSpotById(pair.getSlotId());
                if (spot != null && spot.getType() == SpotType.ELECTRIC && 
                    spot.hasChargingPoint() && isCompatible(spot.getType(), vehicle.getSize(), vehicle.isElectric())) {
                    removeSlotFromAllBSTs(pair.getSlotId());
                    return spot;
                }
            }
        }
        
        for (DistanceSlotPair pair : gateBST) {
            ParkingSpot spot = findSpotById(pair.getSlotId());
            if (spot != null && isCompatible(spot.getType(), vehicle.getSize(), vehicle.isElectric())) {
                removeSlotFromAllBSTs(pair.getSlotId());
                return spot;
            }
        }
        
        return null;
    }
    
    public void onSpotVacated(ParkingSpot spot) {
        if (!isInitialized) return;
        
        for (Map.Entry<Integer, TreeSet<DistanceSlotPair>> entry : gateToSlotBST.entrySet()) {
            int gateId = entry.getKey();
            TreeSet<DistanceSlotPair> bst = entry.getValue();
            double distance = calculateDistanceFromGate(spot.getId(), gateId);
            DistanceSlotPair pair = new DistanceSlotPair(distance, spot.getId());
            bst.add(pair);
        }
    }
    
    private void removeSlotFromAllBSTs(int slotId) {
        for (TreeSet<DistanceSlotPair> bst : gateToSlotBST.values()) {
            bst.removeIf(pair -> pair.getSlotId() == slotId);
        }
    }
    
    private ParkingSpot findSpotById(int slotId) {
        if (allSpots == null) return null;
        for (ParkingSpot spot : allSpots) {
            if (spot.getId() == slotId) {
                return spot;
            }
        }
        return null;
    }
    
    private double calculateDistanceFromGate(int spotId, int gateId) {
        int floor = getFloorFromSpotId(spotId);
        int positionOnFloor = getPositionFromSpotId(spotId);
        
        double verticalDistance = floor * 20.0;
        double horizontalDistance = positionOnFloor * 5.0;
        double gateOffset = (gateId - 1) * 30.0;
        
        return Math.sqrt(Math.pow(verticalDistance, 2) + Math.pow(horizontalDistance + gateOffset, 2));
    }
    
    private int getFloorFromSpotId(int spotId) {
        if (spotId < 100) return 0;
        return spotId / 100;
    }
    
    private int getPositionFromSpotId(int spotId) {
        if (spotId < 100) return spotId;
        return spotId % 100;
    }

    private boolean isCompatible(SpotType spotType, VehicleSize vehicleSize, boolean isElectric) {
        switch (vehicleSize) {
            case SMALL:
                return spotType == SpotType.SMALL || spotType == SpotType.MEDIUM ||
                       spotType == SpotType.LARGE || (isElectric && spotType == SpotType.ELECTRIC);
            case MEDIUM:
                return spotType == SpotType.MEDIUM || spotType == SpotType.LARGE || 
                       (isElectric && spotType == SpotType.ELECTRIC);
            case LARGE:
                return spotType == SpotType.LARGE;
            default:
                return false;
        }
    }
}