package lab.airline.flight.source;

import lab.airline.flight.Route;

import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.Objects;

/** Сведения о рейсе из источника. Пункты маршрута заданы кодами IATA. */
public record FlightDetails(String number, Route route, ZonedDateTime departure, Duration duration) {

    public FlightDetails {
        if (number == null || number.isBlank()) {
            throw new IllegalArgumentException("Номер рейса не может быть пустым");
        }
        Objects.requireNonNull(route, "Маршрут рейса не задан");
        Objects.requireNonNull(departure, "Время вылета не задано");
        Objects.requireNonNull(duration, "Длительность рейса не задана");
        if (duration.isNegative() || duration.isZero()) {
            throw new IllegalArgumentException("Длительность рейса должна быть положительной");
        }
    }
}
