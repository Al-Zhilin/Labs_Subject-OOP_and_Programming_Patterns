package lab.airline.booking.boarding;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.Set;

/** Пул посадочных талонов: талоны создаются заранее, выдаются по запросу и возвращаются обратно. */
public class BoardingPassPool {

    private final int capacity;
    private final Deque<BoardingPass> free = new ArrayDeque<>();
    private final Set<BoardingPass> issued = Collections.newSetFromMap(new IdentityHashMap<>());

    public BoardingPassPool(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Размер пула должен быть больше нуля: " + capacity);
        }
        this.capacity = capacity;
        for (int i = 0; i < capacity; i++) {
            free.push(new BoardingPass());
        }
    }

    /** Выдать талон. Если все выданы, создаётся новый (пул не блокирует работу). */
    public synchronized BoardingPass acquire() {
        BoardingPass pass = free.isEmpty() ? new BoardingPass() : free.pop();
        issued.add(pass);
        return pass;
    }

    /** Принять талон обратно. Состояние очищается здесь, следующий получатель увидит чистый талон. */
    public synchronized void release(BoardingPass pass) {
        if (pass == null) {
            throw new IllegalArgumentException("Талон не задан");
        }
        if (!issued.remove(pass)) {
            throw new IllegalArgumentException("Талон не выдавался этим пулом или уже возвращён");
        }
        pass.reset();
        if (free.size() < capacity) {
            free.push(pass);
        }
    }

    public synchronized int getFreeCount() {
        return free.size();
    }

    public synchronized int getIssuedCount() {
        return issued.size();
    }
}
