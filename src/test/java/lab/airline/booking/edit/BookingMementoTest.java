package lab.airline.booking.edit;

import lab.airline.fare.BusinessFare;
import lab.airline.fare.EconomyFare;
import lab.airline.flight.Flight;
import lab.airline.flight.Route;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookingMementoTest {
    private final Flight flight = new Flight("SU-701", new Route("SVX", "SVO"), 5);
    private final BookingDraft draft = new BookingDraft(flight, "Анна", new EconomyFare(5000));

    @BeforeEach
    void chooseInitialSeatAndBaggage() {
        new SelectSeatCommand(draft, 2).execute();
        new AddBaggageCommand(draft, 10).execute();
    }

    @Test
    void при_отказе_от_серии_правок_восстанавливаются_все_поля() {
        BookingDraft.Snapshot original = draft.snapshot();
        try (var session = new BookingEditSession(draft)) {
            new SelectSeatCommand(draft, 3).execute();
            new AddBaggageCommand(draft, 15).execute();
            new ChangeFareCommand(draft, new BusinessFare(6200)).execute();
            new CancelBookingCommand(draft).execute();
            assertTrue(draft.snapshot().cancelled());
        }
        assertSameValues(original);
        assertEquals(2, draft.toBooking().getSeatNumber());
        assertEquals(0, flight.getSoldSeats());
    }

    @Test
    void последующие_изменения_не_меняют_непрозрачный_снимок() {
        BookingDraft.Snapshot original = draft.snapshot();
        BookingDraft.Memento saved = draft.save();
        new SelectSeatCommand(draft, 4).execute();
        new AddBaggageCommand(draft, 2).execute();
        draft.restoreFrom(saved);
        assertSameValues(original);

        new ChangeFareCommand(draft, new BusinessFare(7000)).execute();
        new CancelBookingCommand(draft).execute();
        draft.restoreFrom(saved);
        assertSameValues(original);
    }

    @Test
    void принятие_сессии_сохраняет_правки() {
        try (var session = new BookingEditSession(draft)) {
            new SelectSeatCommand(draft, 4).execute();
            session.accept();
        }
        assertEquals(4, draft.snapshot().seatNumber());
        assertFalse(draft.snapshot().cancelled());
    }

    @Test
    void чужой_снимок_отклоняется() {
        var another = new BookingDraft(flight, "Пётр", new BusinessFare(5000));
        assertThrows(IllegalArgumentException.class, () -> draft.restoreFrom(another.save()));
        assertEquals(2, draft.snapshot().seatNumber());
    }

    private void assertSameValues(BookingDraft.Snapshot expected) {
        var actual = draft.snapshot();
        assertEquals(expected.seatNumber(), actual.seatNumber());
        assertEquals(expected.baggageKg(), actual.baggageKg());
        assertEquals(expected.fare().getName(), actual.fare().getName());
        assertEquals(expected.fare().getBasePrice(), actual.fare().getBasePrice());
        assertEquals(expected.cancelled(), actual.cancelled());
    }
}
