package lab.airline.schedule;

import lab.airline.flight.Flight;
import lab.airline.flight.Route;
import lab.airline.flight.baggage.BaggagePolicy;

import java.time.LocalDate;

/**
 * Шаблон регулярного рейса: всё, что повторяется, и дата вылета.
 * Неизменяемый: String, Route, int, BaggagePolicy (без состояния) и LocalDate менять нельзя,
 * поэтому копия может делить эти значения с образцом.
 */
public final class FlightTemplate {

    private final String number;
    private final Route route;
    private final int totalSeats;
    private final BaggagePolicy baggagePolicy;
    private final LocalDate departureDate;

    public FlightTemplate(String number, Route route, int totalSeats,
                          BaggagePolicy baggagePolicy, LocalDate departureDate) {
        if (number == null || number.isBlank()) {
            throw new IllegalArgumentException("Номер рейса не может быть пустым");
        }
        if (route == null || baggagePolicy == null || departureDate == null) {
            throw new IllegalArgumentException("Маршрут, правило багажа и дата вылета должны быть заданы");
        }
        if (totalSeats < 1 || totalSeats > Flight.MAX_SEATS) {
            throw new IllegalArgumentException("Общее число мест должно быть от 1 до " + Flight.MAX_SEATS
                    + ", получено: " + totalSeats);
        }
        this.number = number.trim();
        this.route = route;
        this.totalSeats = totalSeats;
        this.baggagePolicy = baggagePolicy;
        this.departureDate = departureDate;
    }

    /** Копия образца с другой датой вылета; остальное не меняется. */
    public FlightTemplate withDepartureDate(LocalDate newDate) {
        return new FlightTemplate(number, route, totalSeats, baggagePolicy, newDate);
    }

    /** Создать рейс по шаблону. */
    public Flight createFlight() {
        return new Flight(number, route, totalSeats, 0, baggagePolicy, departureDate);
    }

    public String getNumber() {
        return number;
    }

    public Route getRoute() {
        return route;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public BaggagePolicy getBaggagePolicy() {
        return baggagePolicy;
    }

    public LocalDate getDepartureDate() {
        return departureDate;
    }
}
