package lab.airline.flight.cabin;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LazyCabinLayoutTest {

    @Test
    void загружает_схему_конкретного_рейса_только_при_первом_чтении() {
        var loads = new AtomicInteger();
        CabinLayoutSource layout = new LazyCabinLayout(() -> {
            loads.incrementAndGet();
            return new CabinLayout("SU-501", List.of(List.of("1A", "1B")));
        });

        assertEquals(0, loads.get());
        CabinLayout first = layout.load();
        assertEquals("SU-501", first.flightNumber());
        assertEquals(List.of(List.of("1A", "1B")), first.rows());
        assertSame(first, layout.load());
        assertEquals(1, loads.get());
    }

    @Test
    void после_ошибки_разрешает_загрузить_схему_заново() {
        var loads = new AtomicInteger();
        CabinLayoutSource layout = new LazyCabinLayout(() -> {
            if (loads.incrementAndGet() == 1) {
                throw new IllegalStateException("Нет связи");
            }
            return new CabinLayout("SU-501", List.of(List.of("1A")));
        });

        assertThrows(IllegalStateException.class, layout::load);
        assertEquals("SU-501", layout.load().flightNumber());
        assertEquals(2, loads.get());
    }

    @Test
    void последующие_изменения_в_исходном_списке_не_меняют_схему() {
        var row = new ArrayList<>(List.of("1A"));
        var rows = new ArrayList<List<String>>();
        rows.add(row);
        var layout = new CabinLayout("SU-501", rows);

        row.add("1B");
        rows.clear();

        assertEquals(List.of(List.of("1A")), layout.rows());
        assertThrows(UnsupportedOperationException.class, () -> layout.rows().getFirst().add("1B"));
    }
}
