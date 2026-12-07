package lab.airline.booking.edit;

import java.util.ArrayDeque;
import java.util.Deque;

/** История успешно выполненных команд с отменой последних действий. */
public class BookingCommandHistory {
    private final int capacity;
    private final Deque<BookingCommand> commands = new ArrayDeque<>();

    public BookingCommandHistory(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Ёмкость истории должна быть положительной");
        }
        this.capacity = capacity;
    }

    public synchronized void execute(BookingCommand command) {
        command.execute();
        commands.addLast(command);
        if (commands.size() > capacity) {
            commands.removeFirst();
        }
    }

    public synchronized boolean undoLast() {
        BookingCommand last = commands.peekLast();
        if (last == null) {
            return false;
        }
        last.undo();
        commands.removeLast();
        return true;
    }

    public synchronized int size() {
        return commands.size();
    }

    public synchronized void clear() {
        commands.clear();
    }
}
