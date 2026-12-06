package lab.airline.fare;

/** Создаёт тариф по классу обслуживания. Клиент работает с типом Fare и не знает конкретный класс. */
public interface FareFactory {

    /** Тариф для класса обслуживания; неизвестный класс отклоняется исключением. */
    Fare create(String serviceClass, double basePrice);
}
