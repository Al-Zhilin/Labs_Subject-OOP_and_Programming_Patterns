package lab.airline.booking.checkout;

import lab.airline.booking.BookingFacade;
import lab.airline.booking.boarding.BoardingPassIssuer;
import lab.airline.booking.boarding.BoardingPassPool;
import lab.airline.booking.payment.InMemoryPaymentGateway;
import lab.airline.fare.EconomyFare;
import lab.airline.flight.Flight;
import lab.airline.flight.Route;
import lab.airline.flight.baggage.OneBagPolicy;
import lab.airline.schedule.Schedule;
import lab.airline.schedule.SchedulePersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookingPipelineTest {
    private final Flight flight = new Flight("SU-701", new Route("SVX", "SVO"), 3, 1, new OneBagPolicy());
    private final PassengerDetails passenger = new PassengerDetails("Анна", "AB123456");
    private final PassengerDetails invalidPassenger = new PassengerDetails("Анна", "BAD");
    private final SchedulePersistence schedule = new SchedulePersistence(new Schedule());
    private final BoardingPassPool pool = new BoardingPassPool(1);
    private final List<String> visited = new ArrayList<>();

    @BeforeEach
    void putFlightInSchedule() {
        schedule.save(flight);
    }

    @Test
    void валидная_заявка_проходит_четыре_звена_и_возвращает_билет() {
        var payment = new InMemoryPaymentGateway(10000);
        BookingResult outcome = pipeline(payment).handle(request(passenger, 2, 25));

        var success = assertInstanceOf(BookingResult.Success.class, outcome);
        assertEquals(6200, success.ticket().paid(), 1e-9);
        assertTrue(success.ticket().boardingPass().contains("Анна"));
        assertEquals(3800, payment.remainingBalance(), 1e-9);
        assertEquals(List.of(3), flight.getFreeSeatNumbers());
        assertEquals(List.of("места", "документы", "багаж", "оплата"), visited);
    }

    @Test
    void занятое_место_прерывает_цепочку_на_первом_звене() {
        assertRejected(request(invalidPassenger, 1, 33), "Место 1", List.of("места"));
    }

    @Test
    void закрытие_продажи_прерывает_цепочку_на_первом_звене() {
        flight.openCheckIn();
        flight.startBoarding();
        assertRejected(request(passenger, 2, 0), "закрыта", List.of("места"));
    }

    @Test
    void неверные_документы_прерывают_цепочку_на_втором_звене() {
        assertRejected(request(invalidPassenger, 2, 33), "документа", List.of("места", "документы"));
    }

    @Test
    void багаж_сверх_лимита_прерывает_цепочку_на_третьем_звене() {
        assertRejected(request(passenger, 2, 33), "багажа", List.of("места", "документы", "багаж"));
    }

    @Test
    void отказ_оплаты_освобождает_место_и_возвращает_причину_клиенту() {
        assertRejected(request(passenger, 2, 25), "недостаточно средств",
                List.of("места", "документы", "багаж", "оплата"));
        assertEquals(1, pool.getFreeCount());
        assertEquals(0, pool.getIssuedCount());
    }

    private void assertRejected(BookingRequest request, String reason, List<String> expectedOrder) {
        var payment = new InMemoryPaymentGateway(10);
        var rejection = assertInstanceOf(BookingResult.Rejected.class, pipeline(payment).handle(request));
        assertTrue(rejection.reason().contains(reason));
        assertEquals(expectedOrder, visited);
        assertEquals(10, payment.remainingBalance(), 1e-9);
        assertEquals(List.of(2, 3), flight.getFreeSeatNumbers());
    }

    private BookingPipeline pipeline(InMemoryPaymentGateway payment) {
        var booking = new BookingPayment(new BookingFacade(schedule, new EconomyFare(5000), payment,
                new BoardingPassIssuer(pool)));
        return new BookingPipeline(List.of(
                record("места", new SeatAvailabilityCheck(schedule)),
                record("документы", new PassengerDocumentsCheck()),
                record("багаж", new BaggageLimitCheck(new BaggageLimit(32)))),
                request -> {
                    visited.add("оплата");
                    return booking.handle(request);
                });
    }

    private BookingCheck record(String name, BookingCheck check) {
        return (request, next) -> {
            visited.add(name);
            return check.handle(request, next);
        };
    }

    private static BookingRequest request(PassengerDetails passenger, int seatNumber, double baggage) {
        return new BookingRequest("SU-701", passenger, seatNumber, baggage);
    }
}
