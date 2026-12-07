package lab.airline.booking.checkout;

import lab.airline.booking.IssuedTicket;

public sealed interface BookingResult permits BookingResult.Success, BookingResult.Rejected {
    record Success(IssuedTicket ticket) implements BookingResult {
    }

    record Rejected(String reason) implements BookingResult {
    }
}
