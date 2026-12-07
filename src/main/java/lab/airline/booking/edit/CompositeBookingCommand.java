package lab.airline.booking.edit;

import java.util.List;

public class CompositeBookingCommand implements BookingCommand {
    private final List<BookingCommand> commands;
    private int applied;

    public CompositeBookingCommand(List<BookingCommand> commands) {
        this.commands = List.copyOf(commands);
        if (this.commands.isEmpty()) {
            throw new IllegalArgumentException("Нужна хотя бы одна вложенная команда");
        }
    }

    @Override
    public synchronized void execute() {
        if (applied > 0) {
            throw new IllegalStateException("Составная команда уже выполнена");
        }
        try {
            for (BookingCommand command : commands) {
                command.execute();
                applied++;
            }
        } catch (RuntimeException | Error failure) {
            try {
                undoApplied();
            } catch (RuntimeException | Error rollbackFailure) {
                failure.addSuppressed(rollbackFailure);
            }
            throw failure;
        }
    }

    @Override
    public synchronized void undo() {
        if (applied == 0) {
            throw new IllegalStateException("Составная команда ещё не выполнена");
        }
        undoApplied();
    }

    private void undoApplied() {
        while (applied > 0) {
            commands.get(applied - 1).undo();
            applied--;
        }
    }
}
