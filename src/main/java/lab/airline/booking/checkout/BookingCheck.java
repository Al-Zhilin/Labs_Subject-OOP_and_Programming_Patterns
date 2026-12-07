package lab.airline.booking.checkout;

/** Звено либо возвращает причину отказа, либо передаёт запрос следующему обработчику. */
@FunctionalInterface
public interface BookingCheck {
    BookingResult handle(BookingRequest request, BookingHandler next);
}
