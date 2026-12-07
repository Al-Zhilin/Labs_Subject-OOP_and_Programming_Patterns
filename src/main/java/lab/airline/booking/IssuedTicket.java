package lab.airline.booking;

public record IssuedTicket(Booking booking, double paid, String boardingPass) {
}
