package lab.airline.flight.source.partner;

/** Учебный контракт внешней системы бронирования. */
@FunctionalInterface
public interface PartnerBookingSystem {

    int SUCCESS = 0;
    int FLIGHT_NOT_FOUND = 10;
    int SERVICE_UNAVAILABLE = 20;
    int TIMEOUT = 21;

    Reply requestFlight(String flightNumber);

    record Reply(int statusCode, FlightData data) {
    }

    /**
     * Коды аэропортов заданы в формате партнёра, время вылета — строкой
     * yyyy-MM-dd HH:mm в местном времени аэропорта вылета.
     */
    record FlightData(String number, String originCode, String destinationCode,
                      String localDeparture, long durationMinutes) {
    }
}
