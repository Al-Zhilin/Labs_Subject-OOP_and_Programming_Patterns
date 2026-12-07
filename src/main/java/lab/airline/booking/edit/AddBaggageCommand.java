package lab.airline.booking.edit;

public final class AddBaggageCommand extends DraftCommand {
    private final double extraKg;

    public AddBaggageCommand(BookingDraft draft, double extraKg) {
        super(draft);
        this.extraKg = extraKg;
    }

    @Override
    protected void apply(BookingDraft draft) {
        draft.addBaggage(extraKg);
    }
}
