package lab.airline.fare;

public class PremiumEconomyFare extends Fare {

    public PremiumEconomyFare(double basePrice) {
        super("Премиум-эконом", basePrice);
    }

    @Override
    protected double getPriceMultiplier() {
        return 1.5;
    }

    @Override
    protected double refundPercent(int daysBefore) {
        return daysBefore >= 2 ? 90 : 50;
    }

    @Override
    protected double exchangeFee(int daysBefore) {
        return 500;
    }
}
