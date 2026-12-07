package lab.airline.presentation.booking;

import lab.airline.booking.checkout.BaggageLimit;
import lab.airline.booking.checkout.BookingRequest;
import lab.airline.booking.checkout.BookingResult;
import lab.airline.booking.checkout.PassengerDetails;
import lab.airline.fare.EconomyFare;
import lab.airline.flight.Flight;
import lab.airline.flight.Route;
import lab.airline.flight.baggage.OneBagPolicy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookingFormMediatorTest {
    private final Flight flight = new Flight("SU-701", new Route("SVX", "SVO"), 4, 1, new OneBagPolicy());
    private final PassengerDetails passenger = new PassengerDetails("Анна", "AB123456");
    private final List<BookingRequest> requests = new ArrayList<>();
    private final BookingFormMediator form = new BookingFormMediator(new EconomyFare(5000), new BaggageLimit(32),
            request -> {
                requests.add(request);
                return new BookingResult.Rejected("Учебный ответ");
            });

    @AfterEach
    void closeForm() {
        form.close();
    }

    @Test
    void поле_рейса_меняет_доступные_места_и_сбрасывает_выбор() {
        form.flight().edit(flight);
        assertEquals(List.of(2, 3, 4), form.availableSeats());
        form.seat().edit(1);
        assertNull(form.seat().value());
        form.seat().edit(3);

        form.flight().edit(new Flight("SU-702", new Route("SVO", "LED"), 2));
        assertEquals(List.of(1, 2), form.availableSeats());
        assertNull(form.seat().value());
        assertFalse(form.payment().isEnabled());
    }

    @Test
    void изменение_багажа_пересчитывает_цену_и_может_заблокировать_оплату() {
        prepareForm();
        assertEquals(5000, form.quotedPrice().orElseThrow(), 1e-9);

        form.baggage().edit(25.0);
        assertEquals(6200, form.quotedPrice().orElseThrow(), 1e-9);
        assertTrue(form.payment().isEnabled());

        form.baggage().edit(33.0);
        assertTrue(form.quotedPrice().isEmpty());
        assertFalse(form.payment().isEnabled());
    }

    @Test
    void валидный_пассажир_включает_кнопку_и_кнопка_передаёт_параметры_заказа() {
        form.flight().edit(flight);
        form.seat().edit(2);
        form.passenger().edit(new PassengerDetails("Анна", "BAD"));
        assertFalse(form.payment().isEnabled());
        form.payment().press();
        assertTrue(requests.isEmpty());

        form.passenger().edit(passenger);
        assertTrue(form.payment().isEnabled());
        assertEquals(new BookingResult.Rejected("Учебный ответ"), form.payment().press());
        assertEquals(List.of(new BookingRequest("SU-701", passenger, 2, 0)), requests);
    }

    @Test
    void начало_посадки_автоматически_отключает_покупку_через_событие_рейса() {
        prepareForm();
        flight.openCheckIn();
        assertTrue(form.payment().isEnabled());

        flight.startBoarding();
        assertEquals(List.of(), form.availableSeats());
        assertNull(form.seat().value());
        assertFalse(form.payment().isEnabled());
    }

    private void prepareForm() {
        form.flight().edit(flight);
        form.passenger().edit(passenger);
        form.seat().edit(2);
    }
}
