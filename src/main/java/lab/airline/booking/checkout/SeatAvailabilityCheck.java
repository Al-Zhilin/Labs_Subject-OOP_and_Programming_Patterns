package lab.airline.booking.checkout;

import lab.airline.flight.Flight;
import lab.airline.schedule.ScheduleRepository;

import java.util.Objects;

public final class SeatAvailabilityCheck implements BookingCheck {
    private final ScheduleRepository schedule;

    public SeatAvailabilityCheck(ScheduleRepository schedule) {
        this.schedule = Objects.requireNonNull(schedule);
    }

    @Override
    public BookingResult handle(BookingRequest request, BookingHandler next) {
        Flight flight = schedule.findByNumber(request.flightNumber()).orElse(null);
        if (flight == null) {
            return new BookingResult.Rejected("Рейс " + request.flightNumber() + " не найден");
        }
        if (!flight.canSellTickets()) {
            return new BookingResult.Rejected("Продажа билетов на рейс " + flight.getNumber() + " закрыта");
        }
        if (!flight.getFreeSeatNumbers().contains(request.seatNumber())) {
            return new BookingResult.Rejected("Место " + request.seatNumber() + " недоступно");
        }
        return next.handle(request);
    }
}
