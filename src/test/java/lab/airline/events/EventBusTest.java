package lab.airline.events;

import lab.airline.flight.Flight;
import lab.airline.flight.Route;
import lab.airline.flight.connection.ConnectionRecalculator;
import lab.airline.flight.connection.ConnectionRecalculator.Connection;
import lab.airline.flight.lifecycle.FlightStatus;
import lab.airline.flight.lifecycle.FlightStatusChanged;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EventBusTest {
    @Test
    void событие_получают_все_подписчики_его_типа() {
        var bus = new EventBus();
        var first = new ArrayList<FlightStatusChanged>();
        var second = new ArrayList<FlightStatusChanged>();
        var other = new ArrayList<String>();
        var event = new FlightStatusChanged("SU-701", new Route("SVX", "SVO"),
                FlightStatus.SCHEDULED, FlightStatus.CHECK_IN);

        try (var a = bus.subscribe(FlightStatusChanged.class, first::add);
             var b = bus.subscribe(FlightStatusChanged.class, second::add);
             var c = bus.subscribe(String.class, other::add)) {
            bus.publish(event);
            bus.publish("другой тип события");
        }
        bus.publish(event);

        assertEquals(List.of(event), first);
        assertEquals(List.of(event), second);
        assertEquals(List.of("другой тип события"), other);
    }

    @Test
    void два_рейса_доставляют_события_пересчёту_стыковки_только_через_шину() {
        var incoming = new Flight("SU-701", new Route("SVX", "SVO"), 5);
        var outgoing = new Flight("SU-702", new Route("SVO", "LED"), 5);
        var pair = new Connection(incoming.getNumber(), outgoing.getNumber());
        var connections = new ConnectionRecalculator(List.of(pair));
        var bus = new EventBus();

        try (var handler = bus.subscribe(FlightStatusChanged.class, connections);
             var first = incoming.subscribeToStatus(bus::publish);
             var second = outgoing.subscribeToStatus(bus::publish)) {
            outgoing.openCheckIn();
            outgoing.startBoarding();
            assertEquals(ConnectionRecalculator.Status.AT_RISK, connections.statuses().get(pair));
            outgoing.depart();
            assertEquals(ConnectionRecalculator.Status.BROKEN, connections.statuses().get(pair));
            incoming.openCheckIn();
            incoming.startBoarding();
            incoming.depart();
            incoming.arrive();
            assertEquals(ConnectionRecalculator.Status.BROKEN, connections.statuses().get(pair));
        }
    }
}
