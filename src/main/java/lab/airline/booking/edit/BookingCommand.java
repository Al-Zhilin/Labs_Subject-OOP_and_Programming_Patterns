package lab.airline.booking.edit;

public interface BookingCommand {
    void execute();
    void undo();
}
