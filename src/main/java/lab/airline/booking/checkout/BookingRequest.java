package lab.airline.booking.checkout;

public record BookingRequest(String flightNumber, PassengerDetails passenger, int seatNumber, double baggageKg) {
}
