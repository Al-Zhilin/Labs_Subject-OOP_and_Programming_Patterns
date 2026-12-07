package lab.airline.booking.checkout;

import java.util.Objects;

public final class BaggageLimitCheck implements BookingCheck {
    private final BaggageLimit limit;

    public BaggageLimitCheck(BaggageLimit limit) {
        this.limit = Objects.requireNonNull(limit);
    }

    @Override
    public BookingResult handle(BookingRequest request, BookingHandler next) {
        if (!limit.allows(request.baggageKg())) {
            return new BookingResult.Rejected("Вес багажа должен быть от 0 до " + limit.maxKg() + " кг");
        }
        return next.handle(request);
    }
}
