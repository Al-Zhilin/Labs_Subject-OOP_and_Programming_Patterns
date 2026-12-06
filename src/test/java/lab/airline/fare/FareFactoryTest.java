package lab.airline.fare;

import lab.airline.flight.Flight;
import lab.airline.flight.Route;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FareFactoryTest {

    private final FareFactory factory = new DefaultFareFactory();

    @ParameterizedTest
    @CsvSource({"Эконом, Эконом", "Бизнес, Бизнес", "Чартер, Чартер"})
    void фабрика_создаёт_тариф_запрошенного_класса(String serviceClass, String expectedName) {
        Fare fare = factory.create(serviceClass, 5000);

        assertEquals(expectedName, fare.getName());
    }

    @Test
    void созданный_тариф_считает_цену_по_своему_множителю() {
        Flight flight = new Flight("SU-1", new Route("Сочи", "Москва"), 100);

        Fare fare = factory.create("Бизнес", 1000);

        assertEquals(2500.0, fare.calculatePrice(flight, 0), 1e-9);
    }

    @Test
    void базовая_цена_передаётся_в_созданный_тариф() {
        Fare fare = factory.create("Эконом", 4321);

        assertEquals(4321.0, fare.getBasePrice(), 1e-9);
    }

    @Test
    void запрос_неизвестного_класса_отклоняется_с_понятным_сообщением() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> factory.create("Космос", 5000));

        assertTrue(e.getMessage().contains("Космос"));
        assertTrue(e.getMessage().contains("Доступные"));
    }

    @Test
    void запрос_без_названия_класса_отклоняется() {
        assertThrows(IllegalArgumentException.class, () -> factory.create(null, 5000));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, -1})
    void недопустимая_цена_отклоняется_тарифом_а_не_фабрикой(double price) {
        assertThrows(IllegalArgumentException.class, () -> factory.create("Эконом", price));
    }

    // ---------- Расширяемость: новая разновидность - одна строка регистрации ----------

    @Test
    void в_стандартном_реестре_премиум_эконома_нет_пока_его_не_зарегистрировали() {
        assertThrows(IllegalArgumentException.class, () -> factory.create("Премиум-эконом", 5000));
    }

    @Test
    void после_регистрации_новая_разновидность_создаётся_без_правки_кода_фабрики() {
        FareFactory extended = new DefaultFareFactory(Map.of(
                "Эконом", EconomyFare::new,
                "Премиум-эконом", PremiumEconomyFare::new));

        Fare fare = extended.create("Премиум-эконом", 5000);

        assertInstanceOf(PremiumEconomyFare.class, fare);
    }

    @Test
    void фабрика_не_создаётся_без_реестра() {
        assertThrows(IllegalArgumentException.class, () -> new DefaultFareFactory(null));
    }
}
