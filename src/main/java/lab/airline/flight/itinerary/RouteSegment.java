package lab.airline.flight.itinerary;

import java.math.BigDecimal;
import java.time.Duration;

/** Общий интерфейс прямого перелёта, пересадки и составного участка. */
public interface RouteSegment {

    Duration duration();

    BigDecimal cost();

    default boolean contains(RouteSegment segment) {
        return this == segment;
    }
}
