package lab.airline.booking.checkout;

import java.util.List;
import java.util.Objects;

public final class BookingPipeline implements BookingHandler {
    private final BookingHandler first;

    public BookingPipeline(List<BookingCheck> checks, BookingHandler payment) {
        BookingHandler chain = Objects.requireNonNull(payment, "Нужно последнее звено оформления");
        for (BookingCheck check : List.copyOf(checks).reversed()) {
            BookingHandler next = chain;
            chain = request -> check.handle(request, next);
        }
        first = chain;
    }

    @Override
    public BookingResult handle(BookingRequest request) {
        return first.handle(Objects.requireNonNull(request));
    }
}
