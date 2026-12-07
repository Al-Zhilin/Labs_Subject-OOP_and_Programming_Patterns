package lab.airline.presentation.booking;

import lab.airline.booking.checkout.BaggageLimit;
import lab.airline.booking.checkout.BookingHandler;
import lab.airline.booking.checkout.BookingRequest;
import lab.airline.booking.checkout.BookingResult;
import lab.airline.booking.checkout.PassengerDetails;
import lab.airline.events.Subscription;
import lab.airline.fare.Fare;
import lab.airline.flight.Flight;

import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;

public final class BookingFormMediator implements AutoCloseable {
    private final Fare fare;
    private final BaggageLimit baggageLimit;
    private final BookingHandler checkout;

    private final FormField<Flight> flight = new FormField<>(null, this::flightChanged);
    private final FormField<PassengerDetails> passenger = new FormField<>(null, ignored -> refresh());
    private final FormField<Integer> seat = new FormField<>(null, ignored -> refresh());
    private final FormField<Double> baggage = new FormField<>(0.0, ignored -> refresh());
    private final PaymentButton payment = new PaymentButton(this::pay);

    private List<Integer> availableSeats = List.of();
    private OptionalDouble quotedPrice = OptionalDouble.empty();
    private Subscription flightSubscription;
    private boolean closed;

    public BookingFormMediator(Fare fare, BaggageLimit baggageLimit, BookingHandler checkout) {
        this.fare = Objects.requireNonNull(fare);
        this.baggageLimit = Objects.requireNonNull(baggageLimit);
        this.checkout = Objects.requireNonNull(checkout);
    }

    public FormField<Flight> flight() {
        return flight;
    }

    public FormField<PassengerDetails> passenger() {
        return passenger;
    }

    public FormField<Integer> seat() {
        return seat;
    }

    public FormField<Double> baggage() {
        return baggage;
    }

    public PaymentButton payment() {
        return payment;
    }

    public List<Integer> availableSeats() {
        return availableSeats;
    }

    public OptionalDouble quotedPrice() {
        return quotedPrice;
    }

    /** Синхронизирует форму с рейсом, в том числе после изменения занятости мест. */
    public void refresh() {
        if (closed) {
            return;
        }
        Flight selected = flight.value();
        boolean salesOpen = selected != null && selected.canSellTickets();
        availableSeats = salesOpen ? List.copyOf(selected.getFreeSeatNumbers()) : List.of();
        if (seat.value() != null && !availableSeats.contains(seat.value())) {
            seat.display(null);
        }
        Double weight = baggage.value();
        quotedPrice = salesOpen && weight != null && baggageLimit.allows(weight)
                ? OptionalDouble.of(fare.calculatePrice(selected, weight))
                : OptionalDouble.empty();
        var passengerDetails = passenger.value();
        payment.setEnabled(seat.value() != null && quotedPrice.isPresent()
                && passengerDetails != null && passengerDetails.hasValidDocuments());
    }

    private void flightChanged(Flight selected) {
        unsubscribeFromFlight();
        seat.display(null);
        if (!closed && selected != null) {
            flightSubscription = selected.subscribeToStatus(ignored -> refresh());
        }
        refresh();
    }

    private BookingResult pay() {
        try {
            return checkout.handle(new BookingRequest(flight.value().getNumber(), passenger.value(),
                    seat.value(), baggage.value()));
        } finally {
            refresh();
        }
    }

    @Override
    public void close() {
        closed = true;
        payment.setEnabled(false);
        unsubscribeFromFlight();
    }

    private void unsubscribeFromFlight() {
        if (flightSubscription != null) {
            flightSubscription.close();
            flightSubscription = null;
        }
    }
}
