package lab.airline.fare.pricing;

/** Правила тарифов: во сколько раз класс обслуживания дороже базовой цены. */
public interface FareRules {

    /** Множитель цены для класса обслуживания; неизвестный класс отклоняется исключением. */
    double multiplierFor(String serviceClass);
}
