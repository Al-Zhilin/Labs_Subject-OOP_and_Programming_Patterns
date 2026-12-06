package lab.airline.schedule;

import lab.airline.flight.Flight;
import lab.airline.flight.Route;
import lab.airline.flight.baggage.OneBagPolicy;
import lab.airline.flight.baggage.TwoBagsPolicy;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ScheduleTemplateTest {

    private static final LocalDate MONDAY = LocalDate.of(2026, 3, 2);
    private static final LocalDate NEXT_MONDAY = LocalDate.of(2026, 3, 9);

    private static FlightTemplate morning() {
        return new FlightTemplate("SU-101", new Route("Краснодар", "Москва"), 150, new OneBagPolicy(), MONDAY);
    }

    private static FlightTemplate evening() {
        return new FlightTemplate("SU-102", new Route("Москва", "Краснодар"), 150, new TwoBagsPolicy(), MONDAY);
    }

    private static ScheduleTemplate sample() {
        ScheduleTemplate template = new ScheduleTemplate("Краснодар - Москва, ежедневно");
        template.addFlight(morning());
        template.addFlight(evening());
        return template;
    }

    // ---------- Независимость копии ----------

    @Test
    void добавление_рейса_в_копию_не_меняет_образец() {
        ScheduleTemplate original = sample();
        ScheduleTemplate copy = original.copy();

        copy.addFlight(morning());

        assertEquals(2, original.getFlights().size());
        assertEquals(3, copy.getFlights().size());
    }

    @Test
    void добавление_рейса_в_образец_не_меняет_уже_сделанную_копию() {
        ScheduleTemplate original = sample();
        ScheduleTemplate copy = original.copy();

        original.addFlight(morning());

        assertEquals(2, copy.getFlights().size());
    }

    @Test
    void копия_и_образец_это_разные_объекты() {
        ScheduleTemplate original = sample();

        assertNotSame(original, original.copy());
    }

    @Test
    void копия_хранит_те_же_данные_что_образец() {
        ScheduleTemplate original = sample();

        ScheduleTemplate copy = original.copy();

        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getFlights().size(), copy.getFlights().size());
    }

    // ---------- Изменение только даты вылета ----------

    @Test
    void копия_с_новой_датой_меняет_дату_у_всех_рейсов() {
        ScheduleTemplate copy = sample().copyWithDepartureDate(NEXT_MONDAY);

        for (FlightTemplate flight : copy.getFlights()) {
            assertEquals(NEXT_MONDAY, flight.getDepartureDate());
        }
    }

    @Test
    void копия_с_новой_датой_не_меняет_образец() {
        ScheduleTemplate original = sample();

        original.copyWithDepartureDate(NEXT_MONDAY);

        for (FlightTemplate flight : original.getFlights()) {
            assertEquals(MONDAY, flight.getDepartureDate());
        }
    }

    @Test
    void копия_с_новой_датой_сохраняет_номер_маршрут_места_и_правило_багажа() {
        FlightTemplate before = morning();
        FlightTemplate after = before.withDepartureDate(NEXT_MONDAY);

        assertEquals(before.getNumber(), after.getNumber());
        assertEquals(before.getRoute(), after.getRoute());
        assertEquals(before.getTotalSeats(), after.getTotalSeats());
        assertSame(before.getBaggagePolicy(), after.getBaggagePolicy());
    }

    @Test
    void неизменяемые_значения_в_копии_общие_с_образцом_и_не_копируются() {
        FlightTemplate before = morning();
        FlightTemplate after = before.withDepartureDate(NEXT_MONDAY);

        assertSame(before.getRoute(), after.getRoute());
    }

    @Test
    void шаблоны_рейсов_в_простой_копии_общие_потому_что_они_неизменяемы() {
        ScheduleTemplate original = sample();

        ScheduleTemplate copy = original.copy();

        assertSame(original.getFlights().get(0), copy.getFlights().get(0));
    }

    // ---------- Создание рейсов по образцу ----------

    @Test
    void по_шаблону_создаётся_рейс_с_нужной_датой_без_проданных_мест() {
        Flight flight = morning().withDepartureDate(NEXT_MONDAY).createFlight();

        assertEquals("SU-101", flight.getNumber());
        assertEquals(NEXT_MONDAY, flight.getDepartureDate());
        assertEquals(0, flight.getSoldSeats());
        assertEquals(150, flight.getTotalSeats());
    }

    @Test
    void из_расписания_создаются_рейсы_по_числу_шаблонов() {
        List<Flight> flights = sample().copyWithDepartureDate(NEXT_MONDAY).createFlights();

        assertEquals(2, flights.size());
        assertEquals(NEXT_MONDAY, flights.get(1).getDepartureDate());
    }

    // ---------- Защита данных ----------

    @Test
    void список_рейсов_нельзя_изменить_снаружи_в_обход_addFlight() {
        ScheduleTemplate template = sample();

        assertThrows(UnsupportedOperationException.class,
                () -> template.getFlights().add(morning()));
    }

    @Test
    void нельзя_добавить_пустой_шаблон_рейса() {
        ScheduleTemplate template = sample();

        assertThrows(IllegalArgumentException.class, () -> template.addFlight(null));
    }

    @Test
    void шаблон_рейса_без_даты_вылета_не_создаётся() {
        assertThrows(IllegalArgumentException.class, () -> new FlightTemplate(
                "SU-1", new Route("Сочи", "Москва"), 100, new OneBagPolicy(), null));
    }

    @Test
    void шаблон_рейса_с_недопустимым_числом_мест_не_создаётся() {
        assertThrows(IllegalArgumentException.class, () -> new FlightTemplate(
                "SU-1", new Route("Сочи", "Москва"), Flight.MAX_SEATS + 1, new OneBagPolicy(), MONDAY));
    }

    @Test
    void расписание_без_названия_не_создаётся() {
        assertThrows(IllegalArgumentException.class, () -> new ScheduleTemplate("  "));
    }
}
