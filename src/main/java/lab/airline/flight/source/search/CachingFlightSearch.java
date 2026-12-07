package lab.airline.flight.source.search;

import lab.airline.flight.source.FlightDetails;
import lab.airline.flight.source.FlightSource;

import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;
import java.util.LinkedHashMap;
import java.util.Objects;

/** Кеширует успешные результаты поиска по точному значению запроса. */
public class CachingFlightSearch implements FlightSource {

    private final FlightSource source;
    private final InstantSource clock;
    private final Duration ttl;
    private final int capacity;
    private final LinkedHashMap<String, Entry> cache = new LinkedHashMap<>(16, 0.75f, true);

    public CachingFlightSearch(FlightSource source, InstantSource clock, Duration ttl, int capacity) {
        this.source = Objects.requireNonNull(source);
        this.clock = Objects.requireNonNull(clock);
        this.ttl = Objects.requireNonNull(ttl);
        if (ttl.isZero() || ttl.isNegative() || capacity < 1) {
            throw new IllegalArgumentException("Срок и ёмкость кеша поиска должны быть положительными");
        }
        this.capacity = capacity;
    }

    @Override
    public synchronized FlightDetails findByNumber(String flightNumber) {
        Entry entry = cache.get(flightNumber);
        if (entry != null && clock.instant().isBefore(entry.expiresAt())) {
            return entry.result();
        }
        cache.remove(flightNumber);
        FlightDetails result = source.findByNumber(flightNumber);
        cache.put(flightNumber, new Entry(result, clock.instant().plus(ttl)));
        if (cache.size() > capacity) {
            cache.pollFirstEntry();
        }
        return result;
    }

    private record Entry(FlightDetails result, Instant expiresAt) {
    }
}
