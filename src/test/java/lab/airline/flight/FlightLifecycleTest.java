package lab.airline.flight;

import lab.airline.flight.lifecycle.FlightStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Map;
import java.util.function.Consumer;

import static lab.airline.flight.lifecycle.FlightStatus.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;

class FlightLifecycleTest {
    private static final Map<FlightStatus, Map<Event, FlightStatus>> TRANSITIONS = Map.of(
            SCHEDULED, Map.of(Event.CHECK_IN, CHECK_IN, Event.CANCEL, CANCELLED),
            CHECK_IN, Map.of(Event.BOARD, BOARDING, Event.CANCEL, CANCELLED),
            BOARDING, Map.of(Event.DEPART, DEPARTED, Event.CANCEL, CANCELLED),
            DEPARTED, Map.of(Event.ARRIVE, ARRIVED),
            ARRIVED, Map.of(),
            CANCELLED, Map.of());

    @ParameterizedTest
    @EnumSource(FlightStatus.class)
    void переходы_соответствуют_матрице(FlightStatus initial) {
        for (Event event : Event.values()) {
            Flight flight = flightIn(initial);
            FlightStatus next = TRANSITIONS.get(initial).get(event);
            String description = initial + " / " + event;

            if (next == null) {
                assertThrows(IllegalStateException.class, () -> event.apply.accept(flight), description);
                assertEquals(initial, flight.status(), description);
            } else {
                event.apply.accept(flight);
                assertEquals(next, flight.status(), description);
            }
            assertEquals(1, flight.getSoldSeats(), description);
        }
    }

    @ParameterizedTest
    @EnumSource(FlightStatus.class)
    void продажа_и_занятие_места_зависят_от_состояния(FlightStatus status) {
        Flight flight = flightIn(status);
        if (status == SCHEDULED || status == CHECK_IN) {
            assertThrows(IllegalArgumentException.class, () -> flight.sellTicket(0));
            assertThrows(IllegalStateException.class, () -> flight.sellTicket(4));
            flight.sellTicket();
            flight.occupySeat(3);
            assertEquals(3, flight.getSoldSeats());
        } else {
            assertThrows(IllegalStateException.class, flight::sellTicket);
            assertThrows(IllegalStateException.class, () -> flight.occupySeat(3));
            assertEquals(1, flight.getSoldSeats());
        }
    }

    @Test
    void с_начала_посадки_вызов_резерва_не_запускает_оформление() {
        Flight flight = flightIn(BOARDING);
        assertThrows(IllegalStateException.class, () -> flight.withSeatReservation(2,
                () -> fail("Вызов оформления после начала посадки")));
        assertEquals(1, flight.getSoldSeats());
    }

    private static Flight flightIn(FlightStatus status) {
        Flight flight = new Flight("SU-602", new Route("SVX", "SVO"), 4, 1);
        switch (status) {
            case SCHEDULED -> { }
            case CANCELLED -> flight.cancel();
            case CHECK_IN -> flight.openCheckIn();
            case BOARDING, DEPARTED, ARRIVED -> {
                flight.openCheckIn();
                flight.startBoarding();
                if (status != BOARDING) {
                    flight.depart();
                }
                if (status == ARRIVED) {
                    flight.arrive();
                }
            }
        }
        assertEquals(status, flight.status());
        return flight;
    }

    private enum Event {
        CHECK_IN(Flight::openCheckIn), BOARD(Flight::startBoarding), DEPART(Flight::depart),
        ARRIVE(Flight::arrive), CANCEL(Flight::cancel);

        private final Consumer<Flight> apply;

        Event(Consumer<Flight> apply) {
            this.apply = apply;
        }
    }
}
