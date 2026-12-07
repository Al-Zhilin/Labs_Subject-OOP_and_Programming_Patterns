package lab.airline.events;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** Синхронно уведомляет подписчиков из снимка списка. */
public final class ListenerRegistry<E> {
    private static final System.Logger LOG = System.getLogger(ListenerRegistry.class.getName());
    private final CopyOnWriteArrayList<Consumer<E>> listeners = new CopyOnWriteArrayList<>();

    public Subscription subscribe(Consumer<? super E> listener) {
        Objects.requireNonNull(listener, "Подписчик не задан");
        Consumer<E> registration = event -> listener.accept(event);
        listeners.add(registration);
        return () -> listeners.remove(registration);
    }

    public void publish(E event) {
        for (Consumer<E> listener : listeners) {
            try {
                listener.accept(event);
            } catch (RuntimeException error) {
                LOG.log(System.Logger.Level.WARNING, "Ошибка подписчика: " + error.getMessage());
            }
        }
    }
}
