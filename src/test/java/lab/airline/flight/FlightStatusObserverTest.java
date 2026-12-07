package lab.airline.flight;

import lab.airline.booking.notifications.PassengerNotifications;
import lab.airline.events.Subscription;
import lab.airline.flight.connection.ConnectionRecalculator;
import lab.airline.flight.connection.ConnectionRecalculator.Connection;
import lab.airline.flight.lifecycle.FlightStatusChanged;
import lab.airline.presentation.DepartureBoard;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static lab.airline.flight.lifecycle.FlightStatus.CHECK_IN;
import static lab.airline.flight.lifecycle.FlightStatus.SCHEDULED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FlightStatusObserverTest {
    private final Flight flight = new Flight("SU-701", new Route("SVX", "SVO"), 5);

    @Test
    void табло_рассылка_и_пересчёт_стыковки_реагируют_на_смену_статуса() {
        var rendered = new ArrayList<String>();
        var messages = new ArrayList<String>();
        var board = new DepartureBoard(rendered::add);
        var notifications = new PassengerNotifications(Map.of("SU-701", List.of("Анна", "Иван")),
                (passenger, event) -> messages.add(passenger + ": " + event.current()));
        var pair = new Connection("SU-701", "SU-702");
        var connections = new ConnectionRecalculator(List.of(pair));

        try (var first = flight.subscribeToStatus(board);
             var second = flight.subscribeToStatus(notifications);
             var third = flight.subscribeToStatus(connections)) {
            flight.cancel();
        }

        assertEquals(List.of("SU-701 | SVX -> SVO | отменён"), rendered);
        assertEquals(rendered.getFirst(), board.rows().get("SU-701"));
        assertEquals(List.of("Анна: CANCELLED", "Иван: CANCELLED"), messages);
        assertEquals(ConnectionRecalculator.Status.BROKEN, connections.statuses().get(pair));
    }

    @Test
    void снятая_подписка_не_получает_переход_и_отказ_перехода_не_публикуется() {
        var events = new ArrayList<FlightStatusChanged>();
        Subscription subscription = flight.subscribeToStatus(events::add);

        assertThrows(IllegalStateException.class, flight::depart);
        assertEquals(List.of(), events);
        flight.openCheckIn();
        subscription.close();
        flight.startBoarding();

        assertEquals(List.of(new FlightStatusChanged("SU-701", flight.getRoute(), SCHEDULED, CHECK_IN)), events);
    }

    @Test
    void самоотписка_и_исключение_оставляют_остальных_подписчиков_в_рассылке() {
        var received = new ArrayList<String>();
        var self = new AtomicReference<Subscription>();
        self.set(flight.subscribeToStatus(event -> {
            received.add("однократно");
            self.get().close();
        }));
        try (var broken = flight.subscribeToStatus(event -> { throw new IllegalStateException("Сбой"); });
             var normal = flight.subscribeToStatus(event -> received.add(event.current().name()))) {
            flight.openCheckIn();
            flight.startBoarding();
        }

        assertEquals(List.of("однократно", "CHECK_IN", "BOARDING"), received);
    }
}
