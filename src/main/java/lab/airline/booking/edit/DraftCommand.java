package lab.airline.booking.edit;

import java.util.Objects;

abstract class DraftCommand implements BookingCommand {
    private final BookingDraft draft;
    private BookingDraft.Snapshot before;
    private BookingDraft.Snapshot after;

    DraftCommand(BookingDraft draft) {
        this.draft = Objects.requireNonNull(draft);
    }

    @Override
    public final void execute() {
        synchronized (draft) {
            if (before != null) {
                throw new IllegalStateException("Команда уже выполнена");
            }
            BookingDraft.Snapshot saved = draft.snapshot();
            apply(draft);
            before = saved;
            after = draft.snapshot();
        }
    }

    @Override
    public final void undo() {
        synchronized (draft) {
            if (before == null) {
                throw new IllegalStateException("Команда ещё не выполнена");
            }
            if (!after.equals(draft.snapshot())) {
                throw new IllegalStateException("Сначала отмените более поздние изменения");
            }
            draft.restore(before);
            before = null;
            after = null;
        }
    }

    protected abstract void apply(BookingDraft draft);
}
