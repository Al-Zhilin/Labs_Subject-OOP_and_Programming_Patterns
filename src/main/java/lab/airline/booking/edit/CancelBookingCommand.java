package lab.airline.booking.edit;

public final class CancelBookingCommand extends DraftCommand {
    public CancelBookingCommand(BookingDraft draft) {
        super(draft);
    }

    @Override
    protected void apply(BookingDraft draft) {
        draft.cancel();
    }
}
