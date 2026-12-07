package lab.airline.events;

import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Consumer;

/** Синхронная доставка по точному типу события. */
public final class EventBus {
    private final ConcurrentMap<Class<?>, ListenerRegistry<Object>> topics = new ConcurrentHashMap<>();

    public <E> Subscription subscribe(Class<E> type, Consumer<? super E> listener) {
        Objects.requireNonNull(type, "Тип события не задан");
        Objects.requireNonNull(listener, "Подписчик не задан");
        return topics.computeIfAbsent(type, ignored -> new ListenerRegistry<>())
                .subscribe(event -> listener.accept(type.cast(event)));
    }

    public void publish(Object event) {
        Objects.requireNonNull(event, "Событие не задано");
        ListenerRegistry<Object> listeners = topics.get(event.getClass());
        if (listeners != null) {
            listeners.publish(event);
        }
    }
}
