package lab.airline.flight.lifecycle;

import lab.airline.flight.Route;

/** Данные о завершённом переходе рейса. */
public record FlightStatusChanged(String flightNumber, Route route, FlightStatus previous, FlightStatus current) {
}
