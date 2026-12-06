package lab.airline.booking;

import lab.airline.flight.Flight;
import lab.airline.flight.Route;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookingBuilderTest {

    private Flight flight() {
        return new Flight("SU-1", new Route("Сочи", "Москва"), 10, 2);
    }

    private BookingBuilder validBuilder(Flight flight) {
        return new BookingBuilder().flight(flight).passenger("Иванов И.").seat(5);
    }

    // ---------- Корректная сборка ----------

    @Test
    void полностью_заполненное_бронирование_собирается() {
        Flight flight = flight();

        Booking booking = new BookingBuilder()
                .flight(flight)
                .passenger("Иванов И.")
                .seat(5)
                .baggageKg(23.5)
                .meal(MealType.VEGETARIAN)
                .insured(true)
                .build();

        assertSame(flight, booking.getFlight());
        assertEquals("Иванов И.", booking.getPassenger());
        assertEquals(5, booking.getSeatNumber());
        assertEquals(23.5, booking.getBaggageKg(), 1e-9);
        assertEquals(MealType.VEGETARIAN, booking.getMeal());
        assertEquals(true, booking.isInsured());
    }

    @Test
    void необязательные_поля_получают_значения_по_умолчанию() {
        Booking booking = validBuilder(flight()).build();

        assertEquals(0.0, booking.getBaggageKg(), 1e-9);
        assertEquals(MealType.NONE, booking.getMeal());
        assertFalse(booking.isInsured());
    }

    @Test
    void имя_пассажира_хранится_без_пробелов_по_краям() {
        Booking booking = validBuilder(flight()).passenger("  Иванов И.  ").build();

        assertEquals("Иванов И.", booking.getPassenger());
    }

    @Test
    void можно_выбрать_первое_и_последнее_свободное_место() {
        Flight flight = flight();

        assertEquals(3, validBuilder(flight).seat(3).build().getSeatNumber());
        assertEquals(10, validBuilder(flight).seat(10).build().getSeatNumber());
    }

    // ---------- Отсутствие обязательных полей ----------

    @Test
    void бронирование_без_места_не_создаётся() {
        BookingBuilder builder = new BookingBuilder().flight(flight()).passenger("Иванов И.");

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void бронирование_без_рейса_не_создаётся() {
        BookingBuilder builder = new BookingBuilder().passenger("Иванов И.").seat(5);

        assertThrows(IllegalStateException.class, builder::build);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void бронирование_без_пассажира_не_создаётся(String passenger) {
        BookingBuilder builder = validBuilder(flight()).passenger(passenger);

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void пустой_строитель_не_создаёт_бронирование() {
        assertThrows(IllegalStateException.class, () -> new BookingBuilder().build());
    }

    // ---------- Нарушение инвариантов ----------

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 11, 100})
    void место_вне_диапазона_рейса_отклоняется(int seat) {
        BookingBuilder builder = validBuilder(flight()).seat(seat);

        assertThrows(IllegalArgumentException.class, builder::build);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2})
    void уже_занятое_место_отклоняется(int seat) {
        BookingBuilder builder = validBuilder(flight()).seat(seat);

        assertThrows(IllegalStateException.class, builder::build);
    }

    @ParameterizedTest
    @ValueSource(doubles = {-0.1, -1, -100})
    void отрицательный_вес_багажа_отклоняется(double kg) {
        BookingBuilder builder = validBuilder(flight()).baggageKg(kg);

        assertThrows(IllegalArgumentException.class, builder::build);
    }

    @Test
    void нулевой_вес_багажа_допустим() {
        Booking booking = validBuilder(flight()).baggageKg(0).build();

        assertEquals(0.0, booking.getBaggageKg(), 1e-9);
    }

    @Test
    void пустое_питание_отклоняется() {
        BookingBuilder builder = validBuilder(flight()).meal(null);

        assertThrows(IllegalArgumentException.class, builder::build);
    }

    // ---------- Неизменяемость ----------

    @Test
    void изменение_строителя_после_сборки_не_меняет_готовое_бронирование() {
        BookingBuilder builder = validBuilder(flight()).baggageKg(10);
        Booking booking = builder.build();

        builder.passenger("Петров П.").seat(7).baggageKg(30).insured(true);

        assertEquals("Иванов И.", booking.getPassenger());
        assertEquals(5, booking.getSeatNumber());
        assertEquals(10.0, booking.getBaggageKg(), 1e-9);
        assertFalse(booking.isInsured());
    }

    @Test
    void сборка_не_занимает_место_на_рейсе() {
        Flight flight = flight();

        validBuilder(flight).build();

        assertEquals(2, flight.getSoldSeats());
    }
}
