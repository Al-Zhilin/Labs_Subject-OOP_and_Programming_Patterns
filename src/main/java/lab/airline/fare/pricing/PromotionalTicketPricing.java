package lab.airline.fare.pricing;

public class PromotionalTicketPricing implements TicketPricingStrategy {
    private final double discount;

    public PromotionalTicketPricing(double discount) {
        if (!Double.isFinite(discount) || discount < 0 || discount > 1) {
            throw new IllegalArgumentException("Скидка должна быть долей от 0 до 1");
        }
        this.discount = discount;
    }

    @Override
    public double price(double farePrice, double loadPercent) {
        return farePrice * (1 - discount);
    }
}
