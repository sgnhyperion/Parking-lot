package factory;

import enums.SpotType;
import models.*;
import strategies.SlotAllocationStrategy;
import strategies.NearestSlotStrategy;
import strategies.PricingStrategy;
import strategies.PerHourPricingStrategy;
import strategies.*;

import java.util.*;

public class ParkingLotFactory {
    
    public static class ParkingLotBuilder {
        private int lotId = 1;
        private int numberOfFloors = 1;
        private int spotsPerFloor = 10;
        private int entryGates = 2;
        private int exitGates = 2;
        private SlotAllocationStrategy allocationStrategy = new NearestSlotStrategy();
        private PricingStrategy pricingStrategy;
        
        public ParkingLotBuilder withLotId(int lotId) {
            this.lotId = lotId;
            return this;
        }
        
        public ParkingLotBuilder withFloors(int floors) {
            this.numberOfFloors = floors;
            return this;
        }
        
        public ParkingLotBuilder withSpotsPerFloor(int spots) {
            this.spotsPerFloor = spots;
            return this;
        }
        
        public ParkingLotBuilder withEntryGates(int gates) {
            this.entryGates = gates;
            return this;
        }
        
        public ParkingLotBuilder withExitGates(int gates) {
            this.exitGates = gates;
            return this;
        }
        
        public ParkingLotBuilder withAllocationStrategy(SlotAllocationStrategy strategy) {
            this.allocationStrategy = strategy;
            return this;
        }
        
        public ParkingLotBuilder withPricingStrategy(PricingStrategy strategy) {
            this.pricingStrategy = strategy;
            return this;
        }
        
        public ParkingLot build() {
            List<ParkingSpot> allSpots = new ArrayList<>();
            
            // Calculate spots per floor distribution
            int smallSpotsPerFloor = (int)(spotsPerFloor * 0.4);
            int mediumSpotsPerFloor = (int)(spotsPerFloor * 0.3);
            int largeSpotsPerFloor = (int)(spotsPerFloor * 0.2);
            int electricSpotsPerFloor = spotsPerFloor - smallSpotsPerFloor - mediumSpotsPerFloor - largeSpotsPerFloor;
            
            // Create spots floor by floor with proper IDs (floor + position format)
            for (int floor = 1; floor <= numberOfFloors; floor++) {
                int positionOnFloor = 1;
                
                // Add small spots for this floor
                for (int i = 0; i < smallSpotsPerFloor; i++) {
                    int spotId = floor * 100 + positionOnFloor++;
                    allSpots.add(new ParkingSpot(spotId, SpotType.SMALL, false));
                }
                
                // Add medium spots for this floor
                for (int i = 0; i < mediumSpotsPerFloor; i++) {
                    int spotId = floor * 100 + positionOnFloor++;
                    allSpots.add(new ParkingSpot(spotId, SpotType.MEDIUM, false));
                }
                
                // Add large spots for this floor
                for (int i = 0; i < largeSpotsPerFloor; i++) {
                    int spotId = floor * 100 + positionOnFloor++;
                    allSpots.add(new ParkingSpot(spotId, SpotType.LARGE, false));
                }
                
                // Add electric spots for this floor (all have charging points)
                for (int i = 0; i < electricSpotsPerFloor; i++) {
                    int spotId = floor * 100 + positionOnFloor++;
                    allSpots.add(new ParkingSpot(spotId, SpotType.ELECTRIC, true));
                }
            }
            
            ParkingLot lot = new ParkingLot(lotId, allSpots, allocationStrategy, numberOfFloors);
            
            // Initialize strategy if it's NearestSlotStrategy
            if (allocationStrategy instanceof NearestSlotStrategy) {
                NearestSlotStrategy nearestStrategy = (NearestSlotStrategy) allocationStrategy;
                nearestStrategy.initialize(allSpots, entryGates);
                
                // Set strategy reference in all spots for callback
                for (ParkingSpot spot : allSpots) {
                    spot.setStrategy(nearestStrategy);
                }
            }
            
            // Add entry gates (only on ground floor)
            for (int i = 1; i <= entryGates; i++) {
                lot.addEntryGate(new EntryGate(i, lot));
            }
            
            // Add exit gates (only on ground floor)
            for (int i = 1; i <= exitGates; i++) {
                lot.addExitGate(new ExitGate(i, pricingStrategy));
            }
            
            return lot;
        }
    }
    
    public static ParkingLot createMultiFloorLot(PricingStrategy pricingStrategy) {
        return new ParkingLotBuilder()
                .withFloors(3)
                .withSpotsPerFloor(20)
                .withEntryGates(2)
                .withExitGates(2)
                .withPricingStrategy(pricingStrategy)
                .build();
    }
    
    public static ParkingLot createSampleLot(int entryGateCount, int exitGateCount) {
        Map<SpotType, Double> rates = Map.of(
                SpotType.SMALL, 5.0,
                SpotType.MEDIUM, 8.0,
                SpotType.LARGE, 12.0,
                SpotType.ELECTRIC, 10.0
        );
        PricingStrategy pricing = new PerHourPricingStrategy(rates, 3.0);
        
        return new ParkingLotBuilder()
                .withFloors(1)
                .withSpotsPerFloor(4)
                .withEntryGates(entryGateCount)
                .withExitGates(exitGateCount)
                .withPricingStrategy(pricing)
                .build();
    }
}
