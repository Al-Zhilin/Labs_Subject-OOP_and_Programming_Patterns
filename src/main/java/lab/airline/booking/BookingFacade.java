package lab.airline.booking;

import lab.airline.booking.boarding.BoardingPassIssuer;
import lab.airline.booking.payment.PaymentGateway;
import lab.airline.fare.Fare;
import lab.airline.flight.Flight;
import lab.airline.schedule.ScheduleRepository;

import java.util.Objects;

public class BookingFacade {

    private final ScheduleRepository schedule;
    private final Fare fare;
    private final PaymentGateway payment;
    private final BoardingPassIssuer boardingPasses;

    public BookingFacade(ScheduleRepository schedule, Fare fare, PaymentGateway payment,
                         BoardingPassIssuer boardingPasses) {
        this.schedule = Objects.requireNonNull(schedule);
        this.fare = Objects.requireNonNull(fare);
        this.payment = Objects.requireNonNull(payment);
        this.boardingPasses = Objects.requireNonNull(boardingPasses);
    }

    public IssuedTicket book(String flightNumber, String passenger, int seatNumber, double baggageKg) {
        Flight flight = schedule.requireByNumber(flightNumber);
        Booking booking = new BookingBuilder().flight(flight).passenger(passenger)
                .seat(seatNumber).baggageKg(baggageKg).build();
        double price = fare.calculatePrice(flight, booking.getBaggageKg());

        return flight.withSeatReservation(booking.getSeatNumber(), () -> {
            IssuedTicket ticket = new IssuedTicket(booking, price, boardingPasses.prepare(booking));
            payment.charge(price);
            return ticket;
        });
    }
}
