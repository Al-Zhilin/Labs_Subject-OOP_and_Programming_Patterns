package lab.airline.fare.pricing;

import lab.airline.flight.Flight;
import lab.airline.flight.Route;
import lab.airline.flight.baggage.OneBagPolicy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketPriceServiceTest {

    private static final Flight FLIGHT =
            new Flight("SU-1", new Route("Сочи", "Москва"), 100, 0, new OneBagPolicy());

    // Этот тест невозможно было написать для одиночки: множитель 3.0 нигде в таблице не задан,
    // а подменить таблицу правил было нечем.
    @Test
    void цена_считается_по_множителю_который_вернули_правила() {
        TicketPriceService service = new TicketPriceService(new FixedFareRules(3.0));

        double price = service.price("Любой", 1000, FLIGHT, 0);

        assertEquals(3000.0, price, 1e-9);
    }

    @Test
    void разные_экземпляры_правил_не_влияют_друг_на_друга() {
        TicketPriceService cheap = new TicketPriceService(new FixedFareRules(1.0));
        TicketPriceService expensive = new TicketPriceService(new FixedFareRules(5.0));

        assertEquals(1000.0, cheap.price("Эконом", 1000, FLIGHT, 0), 1e-9);
        assertEquals(5000.0, expensive.price("Эконом", 1000, FLIGHT, 0), 1e-9);
    }

    @Test
    void к_цене_добавляется_доплата_за_багаж_по_правилу_рейса() {
        TicketPriceService service = new TicketPriceService(new FixedFareRules(2.0));

        double price = service.price("Бизнес", 1000, FLIGHT, 30);

        assertEquals(2000.0 + 4200.0, price, 1e-9);
    }

    @Test
    void сервис_нельзя_создать_без_правил() {
        assertThrows(IllegalArgumentException.class, () -> new TicketPriceService(null));
    }

    @Test
    void базовая_цена_должна_быть_больше_нуля() {
        TicketPriceService service = new TicketPriceService(new FixedFareRules(1.0));

        assertThrows(IllegalArgumentException.class, () -> service.price("Эконом", 0, FLIGHT, 0));
    }

    @Test
    void расчёт_без_рейса_отклоняется() {
        TicketPriceService service = new TicketPriceService(new FixedFareRules(1.0));

        assertThrows(IllegalArgumentException.class, () -> service.price("Эконом", 1000, null, 0));
    }

    // ---------- Рабочая таблица правил ----------

    @Test
    void рабочая_таблица_знает_множители_всех_классов() {
        FareRules rules = new StandardFareRules();

        assertEquals(1.0, rules.multiplierFor("Эконом"), 1e-9);
        assertEquals(2.5, rules.multiplierFor("Бизнес"), 1e-9);
        assertEquals(0.8, rules.multiplierFor("Чартер"), 1e-9);
        assertEquals(1.5, rules.multiplierFor("Премиум-эконом"), 1e-9);
    }

    @Test
    void рабочая_таблица_отклоняет_неизвестный_класс() {
        FareRules rules = new StandardFareRules();

        assertThrows(IllegalArgumentException.class, () -> rules.multiplierFor("Космос"));
    }

    @Test
    void сервис_на_рабочих_правилах_считает_цену_бизнеса() {
        TicketPriceService service = new TicketPriceService(new StandardFareRules());

        assertEquals(2500.0, service.price("Бизнес", 1000, FLIGHT, 0), 1e-9);
    }
}
