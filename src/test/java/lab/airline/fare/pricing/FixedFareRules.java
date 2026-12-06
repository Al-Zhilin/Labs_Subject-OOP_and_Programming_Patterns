package lab.airline.fare.pricing;

/** Заглушка: для любого класса обслуживания возвращает заданный множитель. */
class FixedFareRules implements FareRules {

    private final double multiplier;

    FixedFareRules(double multiplier) {
        this.multiplier = multiplier;
    }

    @Override
    public double multiplierFor(String serviceClass) {
        return multiplier;
    }
}
