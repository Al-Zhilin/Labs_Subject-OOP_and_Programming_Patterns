package lab.airline.flight.itinerary;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Маршрут или участок маршрута, состоящий из других сегментов. */
public class ConnectingRoute implements RouteSegment {

    private final List<RouteSegment> segments = new ArrayList<>();

    public void add(RouteSegment segment) {
        Objects.requireNonNull(segment);
        if (segment.contains(this)) {
            throw new IllegalArgumentException("Сегмент создаёт цикл в маршруте");
        }
        segments.add(segment);
    }

    public boolean remove(RouteSegment segment) {
        return segments.remove(segment);
    }

    @Override
    public Duration duration() {
        Duration total = Duration.ZERO;
        for (RouteSegment segment : segments) {
            total = total.plus(segment.duration());
        }
        return total;
    }

    @Override
    public BigDecimal cost() {
        BigDecimal total = BigDecimal.ZERO;
        for (RouteSegment segment : segments) {
            total = total.add(segment.cost());
        }
        return total;
    }

    @Override
    public boolean contains(RouteSegment segment) {
        return RouteSegment.super.contains(segment)
                || segments.stream().anyMatch(child -> child.contains(segment));
    }
}
