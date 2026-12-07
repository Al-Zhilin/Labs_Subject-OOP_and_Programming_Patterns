package lab.airline.booking.checkout;

@FunctionalInterface
public interface BookingHandler {
    BookingResult handle(BookingRequest request);
}
