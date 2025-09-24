package strategies;

import enums.SpotType;
import models.Ticket;
import java.util.Date;
import java.util.Map;

public class PerHourPricingStrategy implements PricingStrategy {
    private Map<SpotType, Double> hourlyRates;
    private double chargingFeePerHour;

    public PerHourPricingStrategy(Map<SpotType, Double> hourlyRates, double chargingFeePerHour) {
        this.hourlyRates = hourlyRates;
        this.chargingFeePerHour = chargingFeePerHour;
    }

    @Override
    public double calculatePrice(Ticket ticket) {
        long durationMillis = new Date().getTime() - ticket.getEntryTime().getTime();
        double hours = Math.ceil(durationMillis / (1000.0 * 60 * 60));
        double total = hourlyRates.get(ticket.getSpot().getType()) * hours;
        // Only add charging fee if the vehicle is actually using charging
        if (ticket.isUsingCharging()) {
            total += chargingFeePerHour * hours;
        }
        return total;
    }
}
