package lab.airline.flight.source;

/** Источник не ответил в отведённое время. */
public class FlightSourceTimeoutException extends FlightSourceException {

    public FlightSourceTimeoutException(String message) {
        super(message);
    }
}
