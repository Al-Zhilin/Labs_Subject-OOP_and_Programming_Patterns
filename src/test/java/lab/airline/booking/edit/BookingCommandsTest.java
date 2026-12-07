package lab.airline.booking.edit;

import lab.airline.fare.BusinessFare;
import lab.airline.fare.EconomyFare;
import lab.airline.flight.Flight;
import lab.airline.flight.Route;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookingCommandsTest {
    private final Flight flight = new Flight("SU-603", new Route("SVX", "SVO"), 6, 1);
    private final BookingDraft draft = new BookingDraft(flight, "Анна", new EconomyFare(5000));
    private final BookingCommandHistory history = new BookingCommandHistory(5);

    @Test
    void четыре_команды_и_четыре_отмены_восстанавливают_все_поля() {
        var initial = draft.snapshot();
        var business = new BusinessFare(5000);
        history.execute(new SelectSeatCommand(draft, 3));
        history.execute(new AddBaggageCommand(draft, 25));
        history.execute(new ChangeFareCommand(draft, business));
        history.execute(new CancelBookingCommand(draft));

        assertTrue(draft.snapshot().cancelled());
        assertThrows(IllegalStateException.class, draft::toBooking);
        assertTrue(history.undoLast());
        assertFalse(draft.snapshot().cancelled());
        assertSame(business, draft.snapshot().fare());
        assertEquals(3, draft.toBooking().getSeatNumber());
        assertEquals(25, draft.toBooking().getBaggageKg());
        assertTrue(history.undoLast());
        assertSame(initial.fare(), draft.snapshot().fare());
        assertTrue(history.undoLast());
        assertEquals(0, draft.snapshot().baggageKg());
        assertTrue(history.undoLast());
        assertDetails(initial);
        assertFalse(history.undoLast());
        assertEquals(1, flight.getSoldSeats());
    }

    @Test
    void макрокоманда_отменяет_вложенные_операции_в_обратном_порядке() {
        var initial = draft.snapshot();
        history.execute(new CompositeBookingCommand(List.of(
                new SelectSeatCommand(draft, 2), new SelectSeatCommand(draft, 5),
                new AddBaggageCommand(draft, 10))));
        assertEquals(5, draft.toBooking().getSeatNumber());
        assertEquals(10, draft.toBooking().getBaggageKg());
        assertEquals(1, history.size());

        assertTrue(history.undoLast());
        assertDetails(initial);
    }

    @Test
    void ошибка_внутри_макрокоманды_откатывает_пройденные_шаги_без_записи_в_историю() {
        var initial = draft.snapshot();
        var macro = new CompositeBookingCommand(List.of(
                new SelectSeatCommand(draft, 2), new AddBaggageCommand(draft, 10),
                new SelectSeatCommand(draft, 1)));

        assertThrows(IllegalStateException.class, () -> history.execute(macro));
        assertDetails(initial);
        assertEquals(0, history.size());
    }

    @Test
    void история_хранит_только_последние_команды() {
        var bounded = new BookingCommandHistory(1);
        bounded.execute(new SelectSeatCommand(draft, 2));
        bounded.execute(new SelectSeatCommand(draft, 3));

        assertTrue(bounded.undoLast());
        assertEquals(2, draft.snapshot().seatNumber());
        assertFalse(bounded.undoLast());
    }

    @Test
    void ошибка_отдельной_команды_не_изменяет_данные_и_историю() {
        var initial = draft.snapshot();
        assertThrows(IllegalArgumentException.class, () -> history.execute(new AddBaggageCommand(draft, Double.NaN)));
        assertThrows(IllegalArgumentException.class, () -> history.execute(new SelectSeatCommand(draft, 7)));
        assertEquals(0, history.size());
        assertDetails(initial);
    }

    private void assertDetails(BookingDraft.Snapshot expected) {
        BookingDraft.Snapshot actual = draft.snapshot();
        assertEquals(expected.seatNumber(), actual.seatNumber());
        assertEquals(expected.baggageKg(), actual.baggageKg());
        assertEquals(expected.fare().getName(), actual.fare().getName());
        assertEquals(expected.fare().getBasePrice(), actual.fare().getBasePrice());
        assertEquals(expected.cancelled(), actual.cancelled());
    }
}
