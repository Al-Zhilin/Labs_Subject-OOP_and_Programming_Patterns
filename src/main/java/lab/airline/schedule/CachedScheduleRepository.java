package lab.airline.schedule;

import lab.airline.flight.Flight;

import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Заместитель, который хранит общий список рейсов не дольше суток. */
public class CachedScheduleRepository implements ScheduleRepository {

    private static final Duration TTL = Duration.ofDays(1);

    private final ScheduleRepository source;
    private final InstantSource clock;
    private final int maxCachedFlights;
    private List<Flight> snapshot;
    private Instant expiresAt;

    public CachedScheduleRepository(ScheduleRepository source, InstantSource clock, int maxCachedFlights) {
        this.source = Objects.requireNonNull(source);
        this.clock = Objects.requireNonNull(clock);
        if (maxCachedFlights < 1) {
            throw new IllegalArgumentException("Лимит кеша расписания должен быть положительным");
        }
        this.maxCachedFlights = maxCachedFlights;
    }

    @Override
    public synchronized List<Flight> findAll() {
        if (snapshot != null && clock.instant().isBefore(expiresAt)) {
            return snapshot;
        }
        snapshot = null;
        List<Flight> flights = List.copyOf(source.findAll());
        if (flights.size() <= maxCachedFlights) {
            expiresAt = clock.instant().plus(TTL);
            snapshot = flights;
        }
        return flights;
    }

    @Override
    public synchronized Optional<Flight> findByNumber(String number) {
        return source.findByNumber(number);
    }

    @Override
    public synchronized void save(Flight flight) {
        try {
            source.save(flight);
        } finally {
            snapshot = null;
        }
    }
}
