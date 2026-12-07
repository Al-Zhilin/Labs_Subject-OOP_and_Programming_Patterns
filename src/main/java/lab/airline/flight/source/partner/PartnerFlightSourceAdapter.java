package lab.airline.flight.source.partner;

import lab.airline.flight.Route;
import lab.airline.flight.source.FlightDetails;
import lab.airline.flight.source.FlightSource;
import lab.airline.flight.source.FlightSourceException;
import lab.airline.flight.source.FlightSourceTimeoutException;

import java.time.DateTimeException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class PartnerFlightSourceAdapter implements FlightSource {

    private static final DateTimeFormatter LOCAL_TIME = DateTimeFormatter
            .ofPattern("uuuu-MM-dd HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);

    private static final Map<String, Airport> AIRPORTS = Map.of(
            "AP-101", new Airport("SVO", ZoneId.of("Europe/Moscow")),
            "AP-202", new Airport("SVX", ZoneId.of("Asia/Yekaterinburg")),

            "AP-303", new Airport("BER", ZoneId.of("Europe/Berlin"))
    );


    private final PartnerBookingSystem partner;

    public PartnerFlightSourceAdapter(PartnerBookingSystem partner) {
        this.partner = Objects.requireNonNull(partner, "Система партнёра не задана");
    }

    @Override
    public FlightDetails findByNumber(String flightNumber) {
        PartnerBookingSystem.Reply reply = partner.requestFlight(flightNumber);
        if (reply == null) {
            throw new FlightSourceException("Нет ответа партнёра для рейса " + flightNumber);
        }
        PartnerBookingSystem.FlightData data = switch (reply.statusCode()) {
            case PartnerBookingSystem.SUCCESS -> reply.data();
            case PartnerBookingSystem.FLIGHT_NOT_FOUND ->
                    throw new FlightSourceException("Рейс " + flightNumber + " не найден");
            case PartnerBookingSystem.SERVICE_UNAVAILABLE ->
                    throw new FlightSourceException("Система партнёра временно недоступна");
            case PartnerBookingSystem.TIMEOUT ->
                    throw new FlightSourceTimeoutException("Истекло время ожидания ответа по рейсу " + flightNumber);
            default -> throw new FlightSourceException(
                    "Неизвестный код ответа партнёра: " + reply.statusCode());
        };
        if (data == null) {
            throw new FlightSourceException("В ответе партнёра нет данных рейса " + flightNumber);
        }

        try {
            Airport origin = airportFor(data.originCode());
            Airport destination = airportFor(data.destinationCode());
            Route route = new Route(origin.iataCode(), destination.iataCode());
            ZonedDateTime departure = departureAt(data.localDeparture(), origin.zone());
            return new FlightDetails(data.number(), route, departure, Duration.ofMinutes(data.durationMinutes()));
        } catch (DateTimeException | IllegalArgumentException | ArithmeticException e) {
            throw new FlightSourceException("Некорректные данные рейса " + flightNumber + ": " + e.getMessage(), e);
        }
    }

    private static Airport airportFor(String partnerCode) {
        Airport airport = partnerCode == null ? null : AIRPORTS.get(partnerCode);
        if (airport == null) {
            throw new IllegalArgumentException("Неизвестный код аэропорта партнёра: " + partnerCode);
        }
        return airport;
    }

    private static ZonedDateTime departureAt(String value, ZoneId zone) {
        if (value == null) {
            throw new IllegalArgumentException("Время вылета отсутствует");
        }
        LocalDateTime localTime = LocalDateTime.parse(value, LOCAL_TIME);
        List<ZoneOffset> offsets = zone.getRules().getValidOffsets(localTime);
        if (offsets.size() != 1) {
            throw new DateTimeException("Время " + value + " в зоне " + zone
                    + " не позволяет однозначно определить момент вылета");
        }
        return ZonedDateTime.ofStrict(localTime, offsets.getFirst(), zone);
    }

    private record Airport(String iataCode, ZoneId zone) {
    }
}
