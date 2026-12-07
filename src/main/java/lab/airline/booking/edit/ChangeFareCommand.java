package lab.airline.booking.edit;

import lab.airline.fare.Fare;

public final class ChangeFareCommand extends DraftCommand {
    private final Fare fare;

    public ChangeFareCommand(BookingDraft draft, Fare fare) {
        super(draft);
        this.fare = fare;
    }

    @Override
    protected void apply(BookingDraft draft) {
        draft.changeFare(fare);
    }
}
