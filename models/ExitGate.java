package models;

// import models.Ticket;
import strategies.PricingStrategy;

public class ExitGate {
    private int gateId;
    private PricingStrategy pricingStrategy;

    public ExitGate(int gateId, PricingStrategy pricingStrategy) {
        this.gateId = gateId;
        this.pricingStrategy = pricingStrategy;
    }

    public double processExit(Ticket ticket) {
        double price = pricingStrategy.calculatePrice(ticket);
        ticket.getSpot().vacate();
        System.out.println("💰 Ticket " + ticket.getTicketId() + " charges = " + price);
        return price;
    }
}
