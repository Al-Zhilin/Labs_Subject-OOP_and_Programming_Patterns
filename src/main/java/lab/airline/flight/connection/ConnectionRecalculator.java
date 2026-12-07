package lab.airline.flight.connection;

import lab.airline.flight.lifecycle.FlightStatus;
import lab.airline.flight.lifecycle.FlightStatusChanged;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

import static lab.airline.flight.lifecycle.FlightStatus.ARRIVED;
import static lab.airline.flight.lifecycle.FlightStatus.BOARDING;
import static lab.airline.flight.lifecycle.FlightStatus.CANCELLED;
import static lab.airline.flight.lifecycle.FlightStatus.DEPARTED;
import static lab.airline.flight.lifecycle.FlightStatus.SCHEDULED;

public final class ConnectionRecalculator implements Consumer<FlightStatusChanged> {
    public enum Status {
        ON_TRACK, AT_RISK, COMPLETED, BROKEN
    }

    public record Connection(String incoming, String outgoing) {
        public Connection {
            Objects.requireNonNull(incoming);
            Objects.requireNonNull(outgoing);
            if (incoming.equals(outgoing)) {
                throw new IllegalArgumentException("Для стыковки нужны разные рейсы");
            }
        }
    }

    private final Map<Connection, Status> connections = new HashMap<>();
    private final Map<String, FlightStatus> flights = new HashMap<>();

    public ConnectionRecalculator(Collection<Connection> connections) {
        for (Connection connection : connections) {
            this.connections.put(Objects.requireNonNull(connection), Status.ON_TRACK);
            flights.put(connection.incoming(), SCHEDULED);
            flights.put(connection.outgoing(), SCHEDULED);
        }
    }

    @Override
    public synchronized void accept(FlightStatusChanged event) {
        if (flights.replace(event.flightNumber(), event.current()) != null) {
            connections.replaceAll((connection, status) -> recalculate(connection, status));
        }
    }

    public synchronized Map<Connection, Status> statuses() {
        return Map.copyOf(connections);
    }

    private Status recalculate(Connection connection, Status current) {
        if (current == Status.BROKEN || current == Status.COMPLETED) {
            return current;
        }
        FlightStatus incoming = flights.get(connection.incoming());
        FlightStatus outgoing = flights.get(connection.outgoing());
        if (incoming == CANCELLED || outgoing == CANCELLED) {
            return Status.BROKEN;
        }
        if (outgoing == DEPARTED || outgoing == ARRIVED) {
            return incoming == ARRIVED ? Status.COMPLETED : Status.BROKEN;
        }
        return outgoing == BOARDING && incoming != ARRIVED ? Status.AT_RISK : Status.ON_TRACK;
    }
}
