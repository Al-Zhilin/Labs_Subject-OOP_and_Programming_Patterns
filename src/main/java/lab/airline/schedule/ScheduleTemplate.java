package lab.airline.schedule;

import lab.airline.flight.Flight;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Образец расписания: название и список шаблонов рейсов. Прототип: copy() создаёт независимую копию.
 * Список изменяемый, поэтому копируется (глубокая копия по списку). Сами шаблоны рейсов
 * неизменяемы, поэтому в копии они те же объекты, что и в образце.
 */
public class ScheduleTemplate {

    private final String name;
    private final List<FlightTemplate> flights;

    public ScheduleTemplate(String name) {
        this(name, new ArrayList<>());
    }

    private ScheduleTemplate(String name, List<FlightTemplate> flights) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название расписания не может быть пустым");
        }
        this.name = name.trim();
        this.flights = flights;
    }

    public void addFlight(FlightTemplate flight) {
        if (flight == null) {
            throw new IllegalArgumentException("Шаблон рейса не задан");
        }
        flights.add(flight);
    }

    public String getName() {
        return name;
    }

    /** Только для чтения: изменить расписание в обход addFlight нельзя. */
    public List<FlightTemplate> getFlights() {
        return Collections.unmodifiableList(flights);
    }

    /** Независимая копия: добавление рейсов в копию не меняет образец и наоборот. */
    public ScheduleTemplate copy() {
        return new ScheduleTemplate(name, new ArrayList<>(flights));
    }

    /** Копия образца, в которой у всех рейсов другая дата вылета; остальное не меняется. */
    public ScheduleTemplate copyWithDepartureDate(LocalDate newDate) {
        List<FlightTemplate> shifted = new ArrayList<>();
        for (FlightTemplate flight : flights) {
            shifted.add(flight.withDepartureDate(newDate));
        }
        return new ScheduleTemplate(name, shifted);
    }

    /** Создать рейсы по всем шаблонам. */
    public List<Flight> createFlights() {
        List<Flight> result = new ArrayList<>();
        for (FlightTemplate flight : flights) {
            result.add(flight.createFlight());
        }
        return result;
    }
}
