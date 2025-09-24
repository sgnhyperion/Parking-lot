import factory.ParkingLotFactory;
import models.*;
import strategies.PricingStrategy;
import strategies.PerHourPricingStrategy;
import enums.SpotType;
import enums.VehicleSize;

import java.util.Map;
import java.util.HashMap;
import java.util.Scanner;

public class main {
    private static Map<String, Ticket> ticketStorage = new HashMap<>();
    
    public static void main(String[] args) {
        System.out.println("🚗 Welcome to the Parking Lot Management System 🚗\n");
        
        Scanner scanner = new Scanner(System.in);
        System.out.println("Select Pricing Strategy:");
        System.out.println("1. Per Hour Pricing (different rates per spot type)");
        
        int strategyChoice = scanner.nextInt();
        scanner.nextLine();
        
        PricingStrategy pricingStrategy;
        Map<SpotType, Double> hourlyRates = Map.of(
            SpotType.SMALL, 10.0,
            SpotType.MEDIUM, 20.0,
            SpotType.LARGE, 30.0,
            SpotType.ELECTRIC, 25.0
        );
        pricingStrategy = new PerHourPricingStrategy(hourlyRates, 5.0);
        System.out.println("✅ Selected: Per Hour Pricing Strategy\n");
        
        ParkingLot lot = ParkingLotFactory.createMultiFloorLot(pricingStrategy);
        
        System.out.println("Parking Lot Created with:");
        System.out.println("- " + lot.getTotalFloors() + " floors");
        System.out.println("- " + lot.getSpots().size() + " total spots");
        System.out.println("- " + lot.getEntryGates().size() + " entry gates");
        System.out.println("- " + lot.getExitGates().size() + " exit gates\n");
        
        runParkingSystem(lot, scanner);
    }
    
    private static void runParkingSystem(ParkingLot lot, Scanner scanner) {
        while (true) {
            showMenu();
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            switch (choice) {
                case 1:
                    parkVehicle(lot, scanner);
                    break;
                case 2:
                    exitVehicle(lot, scanner);
                    break;
                case 3:
                    System.out.println("Thank you for using Parking Lot Management System! 👋");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
    
    private static void showMenu() {
        System.out.println("\n🚗 Parking Lot Management System");
        System.out.println("1. Park Vehicle");
        System.out.println("2. Exit Vehicle");
        System.out.println("3. Quit");
        System.out.print("Choose an option: ");
    }
    
    private static void parkVehicle(ParkingLot lot, Scanner scanner) {
        System.out.println("\n🚗 Park Vehicle");
        
        System.out.print("Enter vehicle number: ");
        String vehicleNumber = scanner.nextLine();
        
        if (ticketStorage.containsKey(vehicleNumber)) {
            System.out.println("❌ Vehicle " + vehicleNumber + " is already parked!");
            return;
        }
        
        System.out.println("Select vehicle size:");
        System.out.println("1. Small (Bike/Motorcycle)");
        System.out.println("2. Medium (Car)");
        System.out.println("3. Large (Bus/Truck)");
        System.out.print("Choice: ");
        int sizeChoice = scanner.nextInt();
        scanner.nextLine();
        
        VehicleSize size;
        switch (sizeChoice) {
            case 1: size = VehicleSize.SMALL; break;
            case 2: size = VehicleSize.MEDIUM; break;
            case 3: size = VehicleSize.LARGE; break;
            default:
                System.out.println("Invalid choice. Defaulting to Medium.");
                size = VehicleSize.MEDIUM;
        }
        
        boolean isElectric = false;
        boolean wantsCharging = false;
        
        System.out.print("Is this an electric vehicle? (yes/no): ");
        if (scanner.nextLine().toLowerCase().startsWith("y")) {
            isElectric = true;
            System.out.print("Do you want charging? (yes/no): ");
            wantsCharging = scanner.nextLine().toLowerCase().startsWith("y");
        }
        
        System.out.println("Select entry gate:");
        for (int i = 0; i < lot.getEntryGates().size(); i++) {
            System.out.println((i + 1) + ". Gate " + (i + 1));
        }
        System.out.print("Choice: ");
        int gateChoice = scanner.nextInt();
        scanner.nextLine();
        
        if (gateChoice < 1 || gateChoice > lot.getEntryGates().size()) {
            System.out.println("Invalid gate choice.");
            return;
        }
        
        Vehicle vehicle = new Vehicle(vehicleNumber, size, isElectric, wantsCharging);
        EntryGate gate = lot.getEntryGates().get(gateChoice - 1);
        Ticket ticket = gate.generateTicket(vehicle);
        
        if (ticket != null) {
            ticketStorage.put(vehicleNumber, ticket);
            System.out.println("✅ Vehicle parked successfully!");
            System.out.println("   Vehicle: " + vehicleNumber);
            System.out.println("   Spot: " + ticket.getSpot().getId());
            System.out.println("   Type: " + ticket.getSpot().getType());
            System.out.println("   Entry Gate: " + gateChoice);
            if (isElectric && ticket.isUsingCharging()) {
                System.out.println("   Charging: Yes 🔌");
            }
            System.out.println("   Ticket ID: " + ticket.getTicketId());
        } else {
            System.out.println("❌ No available spot found for this vehicle.");
        }
    }
    
    private static void exitVehicle(ParkingLot lot, Scanner scanner) {
        System.out.println("\n🚪 Exit Vehicle");
        System.out.print("Enter your vehicle number: ");
        String vehicleNumber = scanner.nextLine();
        
        Ticket ticket = ticketStorage.get(vehicleNumber);
        if (ticket == null) {
            System.out.println("❌ No ticket found for vehicle: " + vehicleNumber);
            System.out.println("   Please check your vehicle number.");
            return;
        }
        
        System.out.println("Select exit gate:");
        for (int i = 0; i < lot.getExitGates().size(); i++) {
            System.out.println((i + 1) + ". Exit Gate " + (i + 1));
        }
        System.out.print("Choice: ");
        int exitGateChoice = scanner.nextInt();
        scanner.nextLine();
        
        if (exitGateChoice < 1 || exitGateChoice > lot.getExitGates().size()) {
            System.out.println("Invalid exit gate choice.");
            return;
        }
        
        ExitGate exitGate = lot.getExitGates().get(exitGateChoice - 1);
        double price = exitGate.processExit(ticket);
        
        ticketStorage.remove(vehicleNumber);
        
        System.out.println("✅ Vehicle exited successfully!");
        System.out.println("   Vehicle: " + vehicleNumber);
        System.out.println("   Spot: " + ticket.getSpot().getId());
        System.out.println("   Parking Fee: $" + price);
        System.out.println("   Thank you for using our parking service!");
    }
}