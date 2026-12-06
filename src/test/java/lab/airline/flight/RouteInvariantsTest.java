package lab.airline.flight;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RouteInvariantsTest {

    @Test
    void можно_создать_маршрут_с_разными_пунктами() {
        Route route = new Route("Краснодар", "Москва");

        assertEquals("Краснодар -> Москва", route.toString());
    }

    @ParameterizedTest
    @CsvSource({
            "Сочи, Сочи",
            "Сочи, сочи",
            "Сочи, '  Сочи  '",
            "'  СОЧИ ', сочи"
    })
    void пункты_вылета_и_назначения_не_могут_совпадать(String from, String to) {
        assertThrows(IllegalArgumentException.class, () -> new Route(from, to));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void пункт_вылета_не_может_быть_пустым(String from) {
        assertThrows(IllegalArgumentException.class, () -> new Route(from, "Москва"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void пункт_назначения_не_может_быть_пустым(String to) {
        assertThrows(IllegalArgumentException.class, () -> new Route("Сочи", to));
    }

    @Test
    void пробелы_по_краям_пунктов_отбрасываются() {
        Route route = new Route("  Сочи ", " Москва  ");

        assertEquals("Сочи", route.getDeparture());
    }

    @Test
    void изменение_назначения_создаёт_новый_объект_а_старый_остаётся_прежним() {
        Route original = new Route("Сочи", "Москва");

        Route changed = original.withDestination("Казань");

        assertEquals("Москва", original.getDestination());
        assertNotSame(original, changed);
    }

    @Test
    void изменение_назначения_на_пункт_вылета_отклоняется() {
        Route route = new Route("Сочи", "Москва");

        assertThrows(IllegalArgumentException.class, () -> route.withDestination("Сочи"));
    }
}
