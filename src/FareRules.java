import java.util.HashMap;
import java.util.Map;

/**
 * Правила тарифов: во сколько раз каждый класс обслуживания дороже базовой цены.
 * Одиночка: единственный экземпляр, глобальный доступ через getInstance(),
 * таблица правил хранится в статическом поле.
 */
public final class FareRules {

    private static final FareRules INSTANCE = new FareRules();

    private static final Map<String, Double> MULTIPLIERS = new HashMap<>();

    static {
        MULTIPLIERS.put("Эконом", 1.0);
        MULTIPLIERS.put("Бизнес", 2.5);
        MULTIPLIERS.put("Чартер", 0.8);
        MULTIPLIERS.put("Премиум-эконом", 1.5);
    }

    private FareRules() {
    }

    public static FareRules getInstance() {
        return INSTANCE;
    }

    public double multiplierFor(String serviceClass) {
        Double multiplier = MULTIPLIERS.get(serviceClass);
        if (multiplier == null) {
            throw new IllegalArgumentException("Неизвестный класс обслуживания: " + serviceClass);
        }
        return multiplier;
    }

    public void setMultiplier(String serviceClass, double multiplier) {
        if (multiplier <= 0) {
            throw new IllegalArgumentException("Множитель цены должен быть больше нуля: " + multiplier);
        }
        MULTIPLIERS.put(serviceClass, multiplier);
    }
}
