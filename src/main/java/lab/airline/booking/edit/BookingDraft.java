package lab.airline.booking.edit;

import lab.airline.booking.Booking;
import lab.airline.booking.BookingBuilder;
import lab.airline.fare.Fare;
import lab.airline.flight.Flight;

import java.util.Objects;

/** Данные брони до оплаты. Выбор в черновике не занимает место на рейсе. */
public class BookingDraft {
    private final Flight flight;
    private final String passenger;
    private final Object mementoOwner = new Object();
    private Snapshot details;

    public BookingDraft(Flight flight, String passenger, Fare initialFare) {
        this.flight = Objects.requireNonNull(flight);
        if (passenger == null || passenger.isBlank()) {
            throw new IllegalArgumentException("Пассажир не задан");
        }
        this.passenger = passenger.trim();
        details = new Snapshot(null, 0, Objects.requireNonNull(initialFare), false);
    }

    public synchronized Snapshot snapshot() {
        return details;
    }

    public synchronized Memento save() {
        return new Memento(mementoOwner, details);
    }

    public synchronized void restoreFrom(Memento memento) {
        Objects.requireNonNull(memento, "Снимок не задан");
        if (memento.owner != mementoOwner) {
            throw new IllegalArgumentException("Снимок принадлежит другому черновику");
        }
        details = memento.saved;
    }

    public synchronized Booking toBooking() {
        requireActive();
        var builder = new BookingBuilder().flight(flight).passenger(passenger).baggageKg(details.baggageKg());
        if (details.seatNumber() != null) {
            builder.seat(details.seatNumber());
        }
        return builder.build();
    }

    synchronized void selectSeat(int seatNumber) {
        requireActive();
        new BookingBuilder().flight(flight).passenger(passenger).seat(seatNumber).build();
        details = new Snapshot(seatNumber, details.baggageKg(), details.fare(), false);
    }

    synchronized void addBaggage(double extraKg) {
        requireActive();
        double newWeight = details.baggageKg() + extraKg;
        if (extraKg <= 0 || !Double.isFinite(newWeight)) {
            throw new IllegalArgumentException("Добавляемый вес должен быть конечным и положительным");
        }
        details = new Snapshot(details.seatNumber(), newWeight, details.fare(), false);
    }

    synchronized void changeFare(Fare fare) {
        requireActive();
        details = new Snapshot(details.seatNumber(), details.baggageKg(), Objects.requireNonNull(fare), false);
    }

    synchronized void cancel() {
        requireActive();
        details = new Snapshot(details.seatNumber(), details.baggageKg(), details.fare(), true);
    }

    synchronized void restore(Snapshot snapshot) {
        details = snapshot;
    }

    private void requireActive() {
        if (details.cancelled()) {
            throw new IllegalStateException("Бронь отменена");
        }
    }

    public record Snapshot(Integer seatNumber, double baggageKg, Fare fare, boolean cancelled) {
    }

    /** Непрозрачный снимок. Прочитать и восстановить состояние может только BookingDraft. */
    public static final class Memento {
        private final Object owner;
        private final Snapshot saved;

        private Memento(Object owner, Snapshot saved) {
            this.owner = owner;
            this.saved = saved;
        }
    }
}
