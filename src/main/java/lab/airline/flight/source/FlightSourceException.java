package lab.airline.flight.source;

/** Источник отклонил запрос или вернул некорректные данные. */
public class FlightSourceException extends RuntimeException {

    public FlightSourceException(String message) {
        super(message);
    }

    public FlightSourceException(String message, Throwable cause) {
        super(message, cause);
    }
}
