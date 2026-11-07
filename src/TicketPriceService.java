/** Расчёт цены билета по классу обслуживания: множитель берётся из правил тарифов. */
public class TicketPriceService {

    public double price(String serviceClass, double basePrice, Flight flight, double baggageKg) {
        if (basePrice <= 0) {
            throw new IllegalArgumentException("Базовая цена должна быть больше нуля: " + basePrice);
        }
        if (flight == null) {
            throw new IllegalArgumentException("Рейс не задан");
        }
        // Зависимость спрятана внутри метода: по сигнатуре класса её не видно
        double multiplier = FareRules.getInstance().multiplierFor(serviceClass);
        return basePrice * multiplier + flight.getBaggageSurcharge(baggageKg);
    }
}
