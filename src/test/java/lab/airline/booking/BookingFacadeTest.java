package lab.airline.booking;

import lab.airline.booking.boarding.BoardingPass;
import lab.airline.booking.boarding.BoardingPassIssuer;
import lab.airline.booking.boarding.BoardingPassPool;
import lab.airline.booking.payment.InMemoryPaymentGateway;
import lab.airline.fare.EconomyFare;
import lab.airline.flight.Flight;
import lab.airline.flight.Route;
import lab.airline.flight.baggage.OneBagPolicy;
import lab.airline.schedule.Schedule;
import lab.airline.schedule.SchedulePersistence;
import lab.airline.schedule.ScheduleRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookingFacadeTest {

    private final Flight flight = new Flight("SU-501", new Route("SVX", "SVO"), 2, 0, new OneBagPolicy());
    private final ScheduleRepository schedule = new SchedulePersistence(new Schedule());
    private final BoardingPassPool pool = new BoardingPassPool(1);

    @Test
    void оформляет_багаж_занимает_место_списывает_цену_и_выдаёт_талон() {
        var payment = new InMemoryPaymentGateway(10000);
        var facade = facadeWith(payment);

        IssuedTicket ticket = facade.book("SU-501", "Иванов Иван", 2, 25);

        assertSame(flight, ticket.booking().getFlight());
        assertEquals(25, ticket.booking().getBaggageKg());
        assertEquals(6200, ticket.paid());
        assertEquals(3800, payment.remainingBalance());
        assertEquals(List.of(1), flight.getFreeSeatNumbers());
        assertTrue(ticket.boardingPass().contains("Иванов Иван | рейс SU-501 | место 2"));
        assertEquals(0, pool.getIssuedCount());
    }

    @Test
    void отказ_оплаты_освобождает_место_и_позволяет_повторить_бронирование() {
        var payment = new InMemoryPaymentGateway(5000);
        var facade = facadeWith(payment);

        var error = assertThrows(IllegalStateException.class, () -> facade.book("SU-501", "Анна", 1, 25));

        assertTrue(error.getMessage().contains("Оплата отклонена"));
        assertEquals(5000, payment.remainingBalance());
        assertEquals(List.of(1, 2), flight.getFreeSeatNumbers());
        assertEquals(1, pool.getFreeCount());
        assertEquals(0, pool.getIssuedCount());
        assertTrue(facade.book("SU-501", "Пётр", 1, 0).boardingPass().contains("Пётр"));
    }

    @Test
    void ошибка_печати_возвращает_талон_в_пул_и_оставляет_место_и_баланс_доступными() {
        var payment = new InMemoryPaymentGateway(10000);
        var facade = facadeWith(payment);
        String passenger = "А".repeat(BoardingPass.BUFFER_SIZE);

        var error = assertThrows(IllegalArgumentException.class, () -> facade.book("SU-501", passenger, 1, 0));

        assertTrue(error.getMessage().contains("буфер печати"));
        assertEquals(10000, payment.remainingBalance());
        assertEquals(List.of(1, 2), flight.getFreeSeatNumbers());
        assertEquals(1, pool.getFreeCount());
        assertEquals(0, pool.getIssuedCount());
    }

    @Test
    void за_занятое_место_не_списывает_деньги() {
        var payment = new InMemoryPaymentGateway(10000);
        var facade = facadeWith(payment);
        flight.occupySeat(2);

        assertThrows(IllegalStateException.class, () -> facade.book("SU-501", "Анна", 2, 0));
        assertEquals(10000, payment.remainingBalance());
        assertEquals(List.of(1), flight.getFreeSeatNumbers());
    }

    @Test
    void отклоняет_нечисловой_вес_багажа_до_оформления() {
        var payment = new InMemoryPaymentGateway(10000);
        var facade = facadeWith(payment);

        assertThrows(IllegalArgumentException.class, () -> facade.book("SU-501", "Анна", 1, Double.NaN));
        assertEquals(10000, payment.remainingBalance());
        assertEquals(0, flight.getSoldSeats());
    }

    private BookingFacade facadeWith(InMemoryPaymentGateway payment) {
        schedule.save(flight);
        return new BookingFacade(schedule, new EconomyFare(5000), payment, new BoardingPassIssuer(pool));
    }
}
