package lab.airline.fare.pricing;

/** Меняет цену тарифа в зависимости от выбранного способа ценообразования рейса. */
@FunctionalInterface
public interface TicketPricingStrategy {
    double price(double farePrice, double loadPercent);
}
