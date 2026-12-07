package lab.airline.events;

/** Ссылка на подписку. Закрытие прекращает получение следующих событий. */
@FunctionalInterface
public interface Subscription extends AutoCloseable {
    @Override
    void close();
}
