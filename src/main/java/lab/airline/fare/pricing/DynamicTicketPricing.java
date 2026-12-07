package lab.airline.fare.pricing;

public class DynamicTicketPricing implements TicketPricingStrategy {
    @Override
    public double price(double farePrice, double loadPercent) {
        if (loadPercent >= 80) {
            return farePrice * 1.30;
        }
        if (loadPercent >= 50) {
            return farePrice * 1.15;
        }
        return farePrice;
    }
}
