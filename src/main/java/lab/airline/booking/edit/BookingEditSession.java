package lab.airline.booking.edit;

import java.util.Objects;

/** Хранит снимок на время редактирования и восстанавливает его, если правки не приняты. */
public final class BookingEditSession implements AutoCloseable {
    private final BookingDraft draft;
    private BookingDraft.Memento original;

    public BookingEditSession(BookingDraft draft) {
        this.draft = Objects.requireNonNull(draft);
        original = draft.save();
    }

    public void accept() {
        original = null;
    }

    @Override
    public void close() {
        if (original != null) {
            draft.restoreFrom(original);
            original = null;
        }
    }
}
