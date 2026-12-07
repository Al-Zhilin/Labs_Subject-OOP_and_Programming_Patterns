package lab.airline.flight.source.partner;

import lab.airline.flight.source.FlightDetails;
import lab.airline.flight.source.FlightSource;
import lab.airline.flight.source.FlightSourceException;
import lab.airline.flight.source.FlightSourceTimeoutException;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PartnerFlightSourceAdapterTest {

    @Test
    void передаёт_номер_и_преобразует_аэропорты_время_и_длительность() {
        PartnerBookingSystem partner = requestedNumber -> {
            assertEquals("PT-501", requestedNumber);
            return new PartnerBookingSystem.Reply(PartnerBookingSystem.SUCCESS,
                    new PartnerBookingSystem.FlightData(
                            "PT-501", "AP-202", "AP-101", "2027-01-15 09:30", 155));
        };
        FlightSource source = new PartnerFlightSourceAdapter(partner);

        FlightDetails flight = source.findByNumber("PT-501");

        assertEquals("PT-501", flight.number());
        assertEquals("SVX", flight.route().getDeparture());
        assertEquals("SVO", flight.route().getDestination());
        assertEquals(ZoneId.of("Asia/Yekaterinburg"), flight.departure().getZone());
        assertEquals(LocalDateTime.of(2027, 1, 15, 9, 30), flight.departure().toLocalDateTime());
        assertEquals(Instant.parse("2027-01-15T04:30:00Z"), flight.departure().toInstant());
        assertEquals(Duration.ofSeconds(9300), flight.duration());
    }

    @Test
    void превращает_код_отсутствия_рейса_в_исключение_с_номером_рейса() {
        FlightSource source = new PartnerFlightSourceAdapter(number ->
                new PartnerBookingSystem.Reply(PartnerBookingSystem.FLIGHT_NOT_FOUND, null));

        var error = assertThrows(FlightSourceException.class, () -> source.findByNumber("PT-999"));

        assertEquals("Рейс PT-999 не найден", error.getMessage());
    }

    @Test
    void превращает_код_недоступности_в_исключение_источника() {
        FlightSource source = new PartnerFlightSourceAdapter(number ->
                new PartnerBookingSystem.Reply(PartnerBookingSystem.SERVICE_UNAVAILABLE, null));

        var error = assertThrows(FlightSourceException.class, () -> source.findByNumber("PT-501"));

        assertEquals("Система партнёра временно недоступна", error.getMessage());
    }

    @Test
    void переводит_код_таймаута_в_отдельное_исключение() {
        FlightSource source = new PartnerFlightSourceAdapter(number ->
                new PartnerBookingSystem.Reply(PartnerBookingSystem.TIMEOUT, null));

        assertThrows(FlightSourceTimeoutException.class, () -> source.findByNumber("PT-501"));
    }

    @Test
    void сообщает_неизвестный_код_ответа() {
        FlightSource source = new PartnerFlightSourceAdapter(number -> new PartnerBookingSystem.Reply(99, null));

        var error = assertThrows(FlightSourceException.class, () -> source.findByNumber("PT-501"));

        assertTrue(error.getMessage().contains("99"));
    }

    @Test
    void отклоняет_успешный_ответ_без_данных() {
        FlightSource source = new PartnerFlightSourceAdapter(number ->
                new PartnerBookingSystem.Reply(PartnerBookingSystem.SUCCESS, null));

        var error = assertThrows(FlightSourceException.class, () -> source.findByNumber("PT-501"));

        assertTrue(error.getMessage().contains("нет данных рейса PT-501"));
    }

    @Test
    void отклоняет_неизвестный_код_аэропорта() {
        FlightSource source = sourceWithDeparture("AP-999", "2027-01-15 09:30");

        var error = assertThrows(FlightSourceException.class, () -> source.findByNumber("PT-501"));

        assertTrue(error.getMessage().contains("AP-999"));
    }

    @Test
    void отклоняет_несуществующую_дату() {
        FlightSource source = sourceWithDeparture("AP-202", "2027-02-29 09:30");

        assertThrows(FlightSourceException.class, () -> source.findByNumber("PT-501"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"2027-03-28 02:30", "2027-10-31 02:30"})
    void отклоняет_время_без_однозначного_смещения_при_переводе_часов(String localDeparture) {
        FlightSource source = sourceWithDeparture("AP-303", localDeparture);

        var error = assertThrows(FlightSourceException.class, () -> source.findByNumber("PT-501"));

        assertTrue(error.getMessage().contains("не позволяет однозначно определить момент вылета"));
    }

    private static FlightSource sourceWithDeparture(String originCode, String localDeparture) {
        return new PartnerFlightSourceAdapter(number ->
                new PartnerBookingSystem.Reply(PartnerBookingSystem.SUCCESS,
                        new PartnerBookingSystem.FlightData(number, originCode, "AP-101", localDeparture, 155)));
    }
}
