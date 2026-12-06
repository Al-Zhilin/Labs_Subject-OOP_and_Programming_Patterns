package lab.airline.booking;

import lab.airline.flight.Flight;
import lab.airline.flight.Route;
import lab.airline.flight.baggage.NoBaggagePolicy;
import lab.airline.schedule.ScheduleRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Сервис проверяется на дублёрах, написанных вручную: результат не зависит от даты и случайности. */
class BookingServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 1, 10);
    private static final Route ROUTE = new Route("Краснодар", "Москва");

    private static Flight flightDepartingOn(LocalDate date) {
        return new Flight("SU-1", ROUTE, 10, 0, new NoBaggagePolicy(), date);
    }

    private static BookingService service(LocalDate today, int random, ScheduleRepository repository) {
        return new BookingService(new FixedTimeSource(today), new FixedRandomSource(random), repository);
    }

    private static BookingService service(LocalDate today) {
        return service(today, 0, new InMemoryScheduleRepository());
    }

    // ---------- Сбор за позднее бронирование (время) ----------

    @Test
    void за_два_дня_до_вылета_берётся_сбор_десять_процентов_цены() {
        Flight flight = flightDepartingOn(TODAY.plusDays(2));

        double fee = service(TODAY).lateBookingFee(flight, 5000);

        assertEquals(500.0, fee, 1e-9);
    }

    @Test
    void за_три_дня_до_вылета_сбор_не_берётся() {
        Flight flight = flightDepartingOn(TODAY.plusDays(3));

        double fee = service(TODAY).lateBookingFee(flight, 5000);

        assertEquals(0.0, fee, 1e-9);
    }

    @ParameterizedTest
    @CsvSource({"0, 500", "1, 500", "2, 500", "3, 0", "4, 0", "60, 0"})
    void сбор_берётся_только_если_до_вылета_меньше_трёх_дней(int daysBefore, double expected) {
        Flight flight = flightDepartingOn(TODAY.plusDays(daysBefore));

        double fee = service(TODAY).lateBookingFee(flight, 5000);

        assertEquals(expected, fee, 1e-9);
    }

    @Test
    void результат_зависит_от_подставленной_даты_а_не_от_системных_часов() {
        Flight flight = flightDepartingOn(LocalDate.of(2030, 6, 1));

        double farAway = service(LocalDate.of(2030, 1, 1)).lateBookingFee(flight, 1000);
        double lastDay = service(LocalDate.of(2030, 5, 31)).lateBookingFee(flight, 1000);

        assertEquals(0.0, farAway, 1e-9);
        assertEquals(100.0, lastDay, 1e-9);
    }

    @Test
    void сбор_за_вылетевший_рейс_не_считается() {
        Flight flight = flightDepartingOn(TODAY.minusDays(1));

        assertThrows(IllegalStateException.class, () -> service(TODAY).lateBookingFee(flight, 5000));
    }

    @Test
    void сбор_для_рейса_без_даты_вылета_не_считается() {
        Flight flight = new Flight("SU-1", ROUTE, 10);

        assertThrows(IllegalStateException.class, () -> service(TODAY).lateBookingFee(flight, 5000));
    }

    @Test
    void отрицательная_цена_билета_отклоняется() {
        Flight flight = flightDepartingOn(TODAY.plusDays(1));

        assertThrows(IllegalArgumentException.class, () -> service(TODAY).lateBookingFee(flight, -1));
    }

    // ---------- Распределение мест (случайность) ----------

    @Test
    void при_случайном_числе_ноль_выдаётся_первое_свободное_место() {
        Flight flight = flightDepartingOn(TODAY.plusDays(10));

        int seat = service(TODAY, 0, new InMemoryScheduleRepository()).assignRandomSeat(flight);

        assertEquals(1, seat);
    }

    @Test
    void при_случайном_числе_четыре_выдаётся_пятое_свободное_место() {
        Flight flight = flightDepartingOn(TODAY.plusDays(10));

        int seat = service(TODAY, 4, new InMemoryScheduleRepository()).assignRandomSeat(flight);

        assertEquals(5, seat);
    }

    @Test
    void случайный_выбор_идёт_среди_свободных_мест_занятые_пропускаются() {
        Flight flight = new Flight("SU-1", ROUTE, 10, 3, new NoBaggagePolicy(), TODAY.plusDays(10));

        int seat = service(TODAY, 0, new InMemoryScheduleRepository()).assignRandomSeat(flight);

        assertEquals(4, seat);
    }

    @Test
    void выданное_место_становится_занятым() {
        Flight flight = flightDepartingOn(TODAY.plusDays(10));

        service(TODAY, 4, new InMemoryScheduleRepository()).assignRandomSeat(flight);

        assertFalse(flight.getFreeSeatNumbers().contains(5));
        assertEquals(1, flight.getSoldSeats());
    }

    @Test
    void на_заполненном_рейсе_место_не_выдаётся() {
        Flight flight = new Flight("SU-1", ROUTE, 5, 5, new NoBaggagePolicy(), TODAY.plusDays(10));

        assertThrows(IllegalStateException.class, () -> service(TODAY).assignRandomSeat(flight));
    }

    // ---------- Расписание (хранилище) ----------

    @Test
    void добавленный_рейс_сохраняется_в_хранилище() {
        InMemoryScheduleRepository repository = new InMemoryScheduleRepository();
        Flight flight = flightDepartingOn(TODAY.plusDays(10));

        service(TODAY, 0, repository).addToSchedule(flight);

        assertSame(flight, repository.findByNumber("SU-1").orElseThrow());
    }

    @Test
    void рейс_с_уже_существующим_номером_в_расписание_не_добавляется() {
        InMemoryScheduleRepository repository = new InMemoryScheduleRepository();
        BookingService service = service(TODAY, 0, repository);
        service.addToSchedule(flightDepartingOn(TODAY.plusDays(10)));

        assertThrows(IllegalArgumentException.class,
                () -> service.addToSchedule(flightDepartingOn(TODAY.plusDays(20))));

        assertEquals(1, repository.findAll().size());
    }

    @Test
    void билеты_продаются_на_рейс_найденный_в_хранилище() {
        InMemoryScheduleRepository repository = new InMemoryScheduleRepository();
        Flight flight = flightDepartingOn(TODAY.plusDays(10));
        repository.save(flight);

        service(TODAY, 0, repository).sellTickets("SU-1", 4);

        assertEquals(4, flight.getSoldSeats());
    }

    @Test
    void продажа_на_рейс_которого_нет_в_расписании_отклоняется() {
        BookingService service = service(TODAY);

        assertThrows(IllegalArgumentException.class, () -> service.sellTickets("XX-000", 1));
    }

    // ---------- Зависимости обязательны ----------

    @Test
    void сервис_нельзя_создать_без_источника_времени() {
        assertThrows(IllegalArgumentException.class,
                () -> new BookingService(null, new FixedRandomSource(0), new InMemoryScheduleRepository()));
    }

    @Test
    void сервис_нельзя_создать_без_источника_случайности() {
        assertThrows(IllegalArgumentException.class,
                () -> new BookingService(new FixedTimeSource(TODAY), null, new InMemoryScheduleRepository()));
    }

    @Test
    void сервис_нельзя_создать_без_хранилища() {
        assertThrows(IllegalArgumentException.class,
                () -> new BookingService(new FixedTimeSource(TODAY), new FixedRandomSource(0), null));
    }
}
