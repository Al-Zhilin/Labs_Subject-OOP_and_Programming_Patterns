package lab.airline.booking.edit;

public final class SelectSeatCommand extends DraftCommand {
    private final int seatNumber;

    public SelectSeatCommand(BookingDraft draft, int seatNumber) {
        super(draft);
        this.seatNumber = seatNumber;
    }

    @Override
    protected void apply(BookingDraft draft) {
        draft.selectSeat(seatNumber);
    }
}
