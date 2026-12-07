package lab.airline.flight.source.search;

import lab.airline.flight.Route;
import lab.airline.flight.source.FlightDetails;
import lab.airline.flight.source.FlightSource;
import lab.airline.flight.source.FlightSourceException;
import lab.airline.flight.source.FlightSourceTimeoutException;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FlightSearchDecoratorsTest {

    @Test
    void журнал_снаружи_видит_попадание_в_кеш_а_журнал_внутри_видит_только_промах() {
        var requests = new AtomicInteger();
        var outerLog = new ArrayList<String>();
        var innerLog = new ArrayList<String>();
        FlightSource source = number -> {
            requests.incrementAndGet();
            return flight(number);
        };
        FlightSource loggingFirst = new LoggingFlightSearch(
                new CachingFlightSearch(new RetryingFlightSearch(source, 2), () -> Instant.EPOCH,
                        Duration.ofMinutes(5), 10), outerLog::add);
        FlightSource cachingFirst = new CachingFlightSearch(
                new LoggingFlightSearch(new RetryingFlightSearch(source, 2), innerLog::add),
                () -> Instant.EPOCH, Duration.ofMinutes(5), 10);

        assertSame(loggingFirst.findByNumber("PT-501"), loggingFirst.findByNumber("PT-501"));
        assertSame(cachingFirst.findByNumber("PT-501"), cachingFirst.findByNumber("PT-501"));

        assertEquals(2, requests.get());
        assertEquals(List.of("Поиск рейса PT-501", "Поиск рейса PT-501"), outerLog);
        assertEquals(List.of("Поиск рейса PT-501"), innerLog);
    }

    @Test
    void после_таймаута_повторяет_запрос() {
        var requests = new AtomicInteger();
        FlightSource search = new RetryingFlightSearch(number -> {
            if (requests.incrementAndGet() == 1) {
                throw new FlightSourceTimeoutException("Таймаут");
            }
            return flight(number);
        }, 2);

        assertEquals("PT-501", search.findByNumber("PT-501").number());
        assertEquals(2, requests.get());
    }

    @Test
    void останавливается_после_заданного_числа_попыток() {
        var requests = new AtomicInteger();
        FlightSource search = new RetryingFlightSearch(number -> {
            requests.incrementAndGet();
            throw new FlightSourceTimeoutException("Таймаут");
        }, 3);

        assertThrows(FlightSourceTimeoutException.class, () -> search.findByNumber("PT-501"));
        assertEquals(3, requests.get());
    }

    @Test
    void обычную_ошибку_не_повторяет_и_не_кеширует() {
        var requests = new AtomicInteger();
        FlightSource source = number -> {
            requests.incrementAndGet();
            throw new FlightSourceException("Рейс не найден");
        };
        FlightSource search = new CachingFlightSearch(new RetryingFlightSearch(source, 3),
                () -> Instant.EPOCH, Duration.ofMinutes(5), 10);

        assertThrows(FlightSourceException.class, () -> search.findByNumber("PT-999"));
        assertThrows(FlightSourceException.class, () -> search.findByNumber("PT-999"));
        assertEquals(2, requests.get());
    }

    @Test
    void по_истечении_срока_запрашивает_рейс_снова_а_при_переполнении_вытесняет_давний_запрос() {
        var time = new AtomicReference<>(Instant.EPOCH);
        var requests = new ArrayList<String>();
        FlightSource search = new CachingFlightSearch(number -> {
            requests.add(number);
            return flight(number);
        }, time::get, Duration.ofMinutes(5), 2);

        search.findByNumber("A");
        search.findByNumber("B");
        search.findByNumber("A");
        search.findByNumber("C");
        search.findByNumber("A");
        search.findByNumber("B");
        time.set(Instant.EPOCH.plus(Duration.ofMinutes(5)));
        search.findByNumber("B");

        assertEquals(List.of("A", "B", "C", "B", "B"), requests);
    }

    private static FlightDetails flight(String number) {
        return new FlightDetails(number, new Route("SVX", "SVO"),
                Instant.EPOCH.atZone(ZoneOffset.UTC), Duration.ofMinutes(155));
    }
}
