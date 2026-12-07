package lab.airline.flight.source.search;

import lab.airline.flight.source.FlightDetails;
import lab.airline.flight.source.FlightSource;

import java.util.Objects;
import java.util.function.Consumer;

public class LoggingFlightSearch implements FlightSource {

    private final FlightSource source;
    private final Consumer<String> log;

    public LoggingFlightSearch(FlightSource source, Consumer<String> log) {
        this.source = Objects.requireNonNull(source);
        this.log = Objects.requireNonNull(log);
    }

    @Override
    public FlightDetails findByNumber(String flightNumber) {
        log.accept("Поиск рейса " + flightNumber);
        return source.findByNumber(flightNumber);
    }
}
