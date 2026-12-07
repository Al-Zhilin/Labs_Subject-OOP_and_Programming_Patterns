package lab.airline.fare.pricing;

public class BasicTicketPricing implements TicketPricingStrategy {
    @Override
    public double price(double farePrice, double loadPercent) {
        return farePrice;
    }
}
