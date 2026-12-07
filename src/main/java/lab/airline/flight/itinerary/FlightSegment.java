package lab.airline.flight.itinerary;

import lab.airline.flight.source.FlightDetails;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Objects;

public record FlightSegment(FlightDetails flight, BigDecimal cost) implements RouteSegment {

    public FlightSegment {
        Objects.requireNonNull(flight);
        Objects.requireNonNull(cost);
        if (cost.signum() < 0) {
            throw new IllegalArgumentException("Стоимость перелёта не может быть отрицательной");
        }
    }

    @Override
    public Duration duration() {
        return flight.duration();
    }
}
