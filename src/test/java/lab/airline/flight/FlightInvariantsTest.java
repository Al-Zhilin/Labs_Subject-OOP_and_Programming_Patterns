package lab.airline.flight;

import lab.airline.flight.baggage.OneBagPolicy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlightInvariantsTest {

    private static final Route ROUTE = new Route("Краснодар", "Москва");

    private static Flight flight(int total, int sold) {
        return new Flight("SU-1", ROUTE, total, sold);
    }

    // ---------- Проданных мест не больше общего числа ----------

    @Test
    void можно_создать_рейс_где_продано_ровно_столько_мест_сколько_всего() {
        Flight flight = flight(100, 100);

        assertTrue(flight.isFull());
    }

    @Test
    void нельзя_создать_рейс_где_продано_на_одно_место_больше_чем_всего() {
        assertThrows(IllegalArgumentException.class, () -> flight(100, 101));
    }

    @Test
    void нельзя_создать_рейс_с_отрицательным_числом_проданных_мест() {
        assertThrows(IllegalArgumentException.class, () -> flight(100, -1));
    }

    @Test
    void можно_создать_рейс_без_проданных_мест() {
        Flight flight = flight(100, 0);

        assertEquals(0, flight.getSoldSeats());
    }

    // ---------- Продажа не превышает свободные места ----------

    @Test
    void можно_продать_ровно_столько_билетов_сколько_свободных_мест() {
        Flight flight = flight(100, 90);

        flight.sellTicket(10);

        assertEquals(100, flight.getSoldSeats());
    }

    @Test
    void нельзя_продать_на_один_билет_больше_чем_свободных_мест() {
        Flight flight = flight(100, 90);

        assertThrows(IllegalStateException.class, () -> flight.sellTicket(11));
    }

    @Test
    void после_отклонённой_продажи_число_проданных_мест_не_меняется() {
        Flight flight = flight(100, 90);

        assertThrows(IllegalStateException.class, () -> flight.sellTicket(11));

        assertEquals(90, flight.getSoldSeats());
    }

    @Test
    void продажа_без_параметра_занимает_одно_место() {
        Flight flight = flight(100, 0);

        flight.sellTicket();

        assertEquals(1, flight.getSoldSeats());
    }

    @Test
    void в_заполненном_рейсе_нельзя_продать_даже_один_билет() {
        Flight flight = flight(5, 5);

        assertThrows(IllegalStateException.class, flight::sellTicket);
    }

    // ---------- Количество билетов больше нуля ----------

    @Test
    void можно_продать_один_билет() {
        Flight flight = flight(100, 0);

        flight.sellTicket(1);

        assertEquals(1, flight.getSoldSeats());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -3, Integer.MIN_VALUE})
    void нельзя_продать_ноль_или_отрицательное_число_билетов(int count) {
        Flight flight = flight(100, 10);

        assertThrows(IllegalArgumentException.class, () -> flight.sellTicket(count));
    }

    // ---------- Номер рейса непустой ----------

    @Test
    void номер_рейса_хранится_без_лишних_пробелов() {
        Flight flight = new Flight("  SU-1  ", ROUTE, 100);

        assertEquals("SU-1", flight.getNumber());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t", "\n"})
    void нельзя_создать_рейс_с_пустым_номером(String number) {
        assertThrows(IllegalArgumentException.class, () -> new Flight(number, ROUTE, 100));
    }

    // ---------- Общее число мест от 1 до MAX_SEATS ----------

    @ParameterizedTest
    @ValueSource(ints = {1, 2, Flight.MAX_SEATS - 1, Flight.MAX_SEATS})
    void допустимое_число_мест_принимается_включая_границы(int total) {
        Flight flight = flight(total, 0);

        assertEquals(total, flight.getTotalSeats());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, Flight.MAX_SEATS + 1, 10_000})
    void недопустимое_число_мест_отклоняется(int total) {
        assertThrows(IllegalArgumentException.class, () -> flight(total, 0));
    }

    // ---------- Маршрут и правило багажа обязательны ----------

    @Test
    void нельзя_создать_рейс_без_маршрута() {
        assertThrows(IllegalArgumentException.class, () -> new Flight("SU-1", null, 100));
    }

    @Test
    void нельзя_создать_рейс_без_правила_багажа() {
        assertThrows(IllegalArgumentException.class,
                () -> new Flight("SU-1", ROUTE, 100, 0, null));
    }

    // ---------- Счётчик рейсов ----------

    @Test
    void успешно_созданный_рейс_увеличивает_счётчик_на_единицу() {
        int before = Flight.getFlightsCount();

        flight(100, 0);

        assertEquals(before + 1, Flight.getFlightsCount());
    }

    @Test
    void отклонённое_создание_рейса_не_меняет_счётчик() {
        int before = Flight.getFlightsCount();

        assertThrows(IllegalArgumentException.class, () -> flight(100, 101));

        assertEquals(before, Flight.getFlightsCount());
    }

    // ---------- Производные величины ----------

    @Test
    void загрузка_считается_от_общего_числа_мест() {
        Flight flight = flight(200, 50);

        assertEquals(25.0, flight.getLoadPercent(), 1e-9);
    }

    @Test
    void загрузка_пустого_рейса_равна_нулю() {
        assertEquals(0.0, flight(200, 0).getLoadPercent(), 1e-9);
    }

    @Test
    void загрузка_заполненного_рейса_равна_ста_процентам() {
        assertEquals(100.0, flight(200, 200).getLoadPercent(), 1e-9);
    }

    @Test
    void свободные_места_это_разность_общего_и_проданного() {
        assertEquals(70, flight(100, 30).getFreeSeats());
    }

    // ---------- Занятие конкретного места ----------

    @Test
    void занятое_место_исчезает_из_списка_свободных() {
        Flight flight = flight(5, 0);

        flight.occupySeat(3);

        assertEquals(java.util.List.of(1, 2, 4, 5), flight.getFreeSeatNumbers());
    }

    @Test
    void нельзя_занять_уже_занятое_место() {
        Flight flight = flight(5, 2);

        assertThrows(IllegalStateException.class, () -> flight.occupySeat(2));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 6})
    void нельзя_занять_место_с_несуществующим_номером(int seatNumber) {
        Flight flight = flight(5, 0);

        assertThrows(IllegalArgumentException.class, () -> flight.occupySeat(seatNumber));
    }

    @Test
    void список_свободных_мест_это_копия_и_его_изменение_не_влияет_на_рейс() {
        Flight flight = flight(5, 0);

        flight.getFreeSeatNumbers().clear();

        assertEquals(5, flight.getFreeSeats());
    }

    // ---------- Багаж ----------

    @Test
    void отрицательный_вес_багажа_отклоняется() {
        Flight flight = flight(100, 0);

        assertThrows(IllegalArgumentException.class, () -> flight.getBaggageSurcharge(-0.1));
    }

    @Test
    void доплата_за_багаж_берётся_по_правилу_рейса() {
        Flight flight = new Flight("SU-1", ROUTE, 100, 0, new OneBagPolicy());

        assertEquals(600.0 * 7, flight.getBaggageSurcharge(30), 1e-9);
    }
}
