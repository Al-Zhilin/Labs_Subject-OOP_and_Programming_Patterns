package lab.airline.booking.notifications;

import lab.airline.flight.lifecycle.FlightStatusChanged;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class PassengerNotifications implements Consumer<FlightStatusChanged> {
    private final Map<String, List<String>> passengers;
    private final BiConsumer<String, FlightStatusChanged> send;

    public PassengerNotifications(Map<String, List<String>> passengers, BiConsumer<String, FlightStatusChanged> send) {
        var copy = new HashMap<String, List<String>>();
        passengers.forEach((flight, addresses) -> copy.put(flight, List.copyOf(addresses)));
        this.passengers = Map.copyOf(copy);
        this.send = Objects.requireNonNull(send);
    }

    @Override
    public void accept(FlightStatusChanged event) {
        for (String passenger : passengers.getOrDefault(event.flightNumber(), List.of())) {
            send.accept(passenger, event);
        }
    }
}
