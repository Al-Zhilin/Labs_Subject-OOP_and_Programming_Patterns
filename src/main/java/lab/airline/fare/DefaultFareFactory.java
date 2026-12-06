package lab.airline.fare;

import java.util.Map;
import java.util.TreeSet;
import java.util.function.DoubleFunction;

/**
 * Фабрика с реестром разновидностей: класс обслуживания -> способ создать тариф.
 * Новая разновидность добавляется одной строкой регистрации, условных операторов нет.
 */
public class DefaultFareFactory implements FareFactory {

    private final Map<String, DoubleFunction<Fare>> registry;

    public DefaultFareFactory() {
        this(Map.of(
                "Эконом", EconomyFare::new,
                "Бизнес", BusinessFare::new,
                "Чартер", CharterFare::new));
    }

    public DefaultFareFactory(Map<String, DoubleFunction<Fare>> registry) {
        if (registry == null) {
            throw new IllegalArgumentException("Реестр тарифов не задан");
        }
        this.registry = Map.copyOf(registry);
    }

    @Override
    public Fare create(String serviceClass, double basePrice) {
        DoubleFunction<Fare> creator = serviceClass == null ? null : registry.get(serviceClass.trim());
        if (creator == null) {
            throw new IllegalArgumentException("Неизвестный класс обслуживания: " + serviceClass
                    + ". Доступные: " + new TreeSet<>(registry.keySet()));
        }
        return creator.apply(basePrice);
    }
}
