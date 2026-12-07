package lab.airline.booking.checkout;

public record BaggageLimit(double maxKg) {
    public BaggageLimit {
        if (!Double.isFinite(maxKg) || maxKg < 0) {
            throw new IllegalArgumentException("Лимит веса должен быть конечным и неотрицательным");
        }
    }

    public boolean allows(double weightKg) {
        return weightKg >= 0 && weightKg <= maxKg;
    }
}
