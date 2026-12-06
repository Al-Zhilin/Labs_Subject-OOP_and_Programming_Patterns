package lab.airline.fare.pricing;

import java.util.Map;

/**
 * Рабочая таблица правил. Обычный класс с публичным конструктором: единственность экземпляра
 * обеспечивает место сборки программы (Main), которое создаёт его один раз.
 */
public class StandardFareRules implements FareRules {

    private final Map<String, Double> multipliers = Map.of(
            "Эконом", 1.0,
            "Бизнес", 2.5,
            "Чартер", 0.8,
            "Премиум-эконом", 1.5);

    @Override
    public double multiplierFor(String serviceClass) {
        Double multiplier = multipliers.get(serviceClass);
        if (multiplier == null) {
            throw new IllegalArgumentException("Неизвестный класс обслуживания: " + serviceClass);
        }
        return multiplier;
    }
}
