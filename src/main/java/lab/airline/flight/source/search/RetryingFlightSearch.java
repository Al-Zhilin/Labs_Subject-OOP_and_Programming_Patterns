package lab.airline.flight.source.search;

import lab.airline.flight.source.FlightDetails;
import lab.airline.flight.source.FlightSource;
import lab.airline.flight.source.FlightSourceTimeoutException;

import java.util.Objects;

public class RetryingFlightSearch implements FlightSource {

    private final FlightSource source;
    private final int maxAttempts;

    public RetryingFlightSearch(FlightSource source, int maxAttempts) {
        this.source = Objects.requireNonNull(source);
        if (maxAttempts < 1) {
            throw new IllegalArgumentException("Нужна хотя бы одна попытка поиска");
        }
        this.maxAttempts = maxAttempts;
    }

    @Override
    public FlightDetails findByNumber(String flightNumber) {
        for (int attempt = 1; ; attempt++) {
            try {
                return source.findByNumber(flightNumber);
            } catch (FlightSourceTimeoutException error) {
                if (attempt == maxAttempts) {
                    throw error;
                }
            }
        }
    }
}
