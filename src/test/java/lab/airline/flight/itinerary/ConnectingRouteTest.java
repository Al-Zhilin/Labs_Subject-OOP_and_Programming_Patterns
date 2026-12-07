package lab.airline.flight.itinerary;

import lab.airline.flight.Route;
import lab.airline.flight.source.FlightDetails;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConnectingRouteTest {

    @Test
    void считает_время_пересадки_и_стоимость_вложенных_перелётов() {
        ConnectingRoute onward = new ConnectingRoute();
        onward.add(new Layover(Duration.ofMinutes(50)));
        onward.add(flight("PT-502", "SVO", "BER", 180, "6200.75"));
        ConnectingRoute trip = new ConnectingRoute();
        trip.add(flight("PT-501", "SVX", "SVO", 155, "4800.50"));
        trip.add(onward);

        RouteSegment segment = trip;
        assertEquals(Duration.ofMinutes(385), segment.duration());
        assertEquals(new BigDecimal("11001.25"), segment.cost());
    }

    @Test
    void отвергает_добавление_себя_в_собственные_потомки() {
        ConnectingRoute trip = new ConnectingRoute();

        assertThrows(IllegalArgumentException.class, () -> trip.add(trip));
        assertEquals(Duration.ZERO, trip.duration());
    }

    @Test
    void отвергает_добавление_предка_через_несколько_узлов() {
        ConnectingRoute root = new ConnectingRoute();
        ConnectingRoute middle = new ConnectingRoute();
        ConnectingRoute deepest = new ConnectingRoute();
        root.add(middle);
        middle.add(deepest);

        assertThrows(IllegalArgumentException.class, () -> deepest.add(root));
        assertEquals(BigDecimal.ZERO, root.cost());
    }

    @Test
    void после_удаления_сегмента_пересчитывает_итог() {
        ConnectingRoute trip = new ConnectingRoute();
        RouteSegment layover = new Layover(Duration.ofMinutes(30));
        trip.add(layover);

        assertTrue(trip.remove(layover));
        assertEquals(Duration.ZERO, trip.duration());
    }

    private static FlightSegment flight(String flightNumber, String from, String to, int minutes, String cost) {
        var details = new FlightDetails(flightNumber, new Route(from, to), Instant.EPOCH.atZone(ZoneOffset.UTC),
                Duration.ofMinutes(minutes));
        return new FlightSegment(details, new BigDecimal(cost));
    }
}
