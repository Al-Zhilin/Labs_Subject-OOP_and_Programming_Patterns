package lab.airline.flight.itinerary;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Objects;

/** Время ожидания между перелётами. */
public record Layover(Duration duration) implements RouteSegment {

    public Layover {
        Objects.requireNonNull(duration);
        if (duration.isNegative()) {
            throw new IllegalArgumentException("Время пересадки не может быть отрицательным");
        }
    }

    @Override
    public BigDecimal cost() {
        return BigDecimal.ZERO;
    }
}
