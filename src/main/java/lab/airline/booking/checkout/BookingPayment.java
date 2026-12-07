package lab.airline.booking.checkout;

import lab.airline.booking.BookingFacade;

import java.util.Objects;

/** Последнее звено использует действующий сценарий оплаты и выдачи талона. */
public final class BookingPayment implements BookingHandler {
    private final BookingFacade facade;

    public BookingPayment(BookingFacade facade) {
        this.facade = Objects.requireNonNull(facade);
    }

    @Override
    public BookingResult handle(BookingRequest request) {
        try {
            return new BookingResult.Success(facade.book(request.flightNumber(), request.passenger().name(),
                    request.seatNumber(), request.baggageKg()));
        } catch (IllegalArgumentException | IllegalStateException error) {
            return new BookingResult.Rejected(Objects.toString(error.getMessage(), "Оформление не удалось"));
        }
    }
}
