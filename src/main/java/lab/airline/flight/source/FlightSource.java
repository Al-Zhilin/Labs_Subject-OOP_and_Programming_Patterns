package lab.airline.flight.source;

/** Источник сведений о рейсе в формате проекта. */
public interface FlightSource {

    /**
     * Возвращает сведения о рейсе по номеру.
     * @throws FlightSourceException если источник не смог вернуть корректные сведения
     */
    FlightDetails findByNumber(String flightNumber);
}
