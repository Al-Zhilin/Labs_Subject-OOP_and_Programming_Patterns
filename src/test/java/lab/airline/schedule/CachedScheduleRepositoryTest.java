package lab.airline.schedule;

import lab.airline.flight.Flight;
import lab.airline.flight.Route;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CachedScheduleRepositoryTest {

    private final AtomicReference<Instant> time = new AtomicReference<>(Instant.EPOCH);
    private final CountingSchedule source = new CountingSchedule();
    private final Flight firstFlight = new Flight("SU-501", new Route("SVX", "SVO"), 2);

    @BeforeEach
    void заполняет_исходное_расписание() {
        source.save(firstFlight);
    }

    @Test
    void загружает_расписание_повторно_ровно_через_сутки() {
        ScheduleRepository proxy = new CachedScheduleRepository(source, time::get, 10);
        assertEquals(0, source.reads);

        List<Flight> first = proxy.findAll();
        source.save(new Flight("SU-502", new Route("SVO", "BER"), 2));
        time.set(Instant.EPOCH.plus(Duration.ofHours(23)));
        assertSame(first, proxy.findAll());
        assertEquals(1, source.reads);

        time.set(Instant.EPOCH.plus(Duration.ofDays(1)));
        assertEquals(2, proxy.findAll().size());
        assertEquals(2, source.reads);
    }

    @Test
    void запись_через_заместителя_сбрасывает_кеш_до_истечения_суток() {
        ScheduleRepository proxy = new CachedScheduleRepository(source, time::get, 10);
        assertEquals(List.of(firstFlight), proxy.findAll());

        var another = new Flight("SU-502", new Route("SVO", "BER"), 2);
        proxy.save(another);

        assertEquals(List.of(firstFlight, another), proxy.findAll());
        assertEquals(2, source.reads);
    }

    @Test
    void большой_снимок_сверх_лимита_не_оставляет_в_памяти() {
        ScheduleRepository proxy = new CachedScheduleRepository(source, time::get, 1);
        source.save(new Flight("SU-502", new Route("SVO", "BER"), 2));

        assertEquals(2, proxy.findAll().size());
        assertEquals(2, proxy.findAll().size());
        assertEquals(2, source.reads);
    }

    @Test
    void поиск_одного_рейса_работает_по_правилам_источника_а_список_защищён_от_правок() {
        ScheduleRepository proxy = new CachedScheduleRepository(source, time::get, 10);
        List<Flight> snapshot = proxy.findAll();
        firstFlight.occupySeat(2);

        assertSame(firstFlight, proxy.findByNumber(" su-501 ").orElseThrow());
        assertEquals(List.of(1), snapshot.getFirst().getFreeSeatNumbers());
        assertTrue(proxy.findByNumber("SU-999").isEmpty());
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        assertEquals(1, source.reads);
    }

    private static class CountingSchedule extends SchedulePersistence {

        private int reads;

        CountingSchedule() {
            super(new Schedule());
        }

        @Override
        public List<Flight> findAll() {
            reads++;
            return super.findAll();
        }
    }
}
