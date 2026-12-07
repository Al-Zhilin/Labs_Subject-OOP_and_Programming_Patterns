package lab.airline.fare.pricing;

import lab.airline.flight.Flight;

/** Расчёт цены билета по классу обслуживания: множитель берётся из правил тарифов. */
public class TicketPriceService {

    private final FareRules rules;

    public TicketPriceService(FareRules rules) {
        if (rules == null) {
            throw new IllegalArgumentException("Правила тарифов не заданы");
        }
        this.rules = rules;
    }

    public double price(String serviceClass, double basePrice, Flight flight, double baggageKg) {
        if (basePrice <= 0) {
            throw new IllegalArgumentException("Базовая цена должна быть больше нуля: " + basePrice);
        }
        if (flight == null) {
            throw new IllegalArgumentException("Рейс не задан");
        }
        return flight.priceForFare(basePrice * rules.multiplierFor(serviceClass)) + flight.getBaggageSurcharge(baggageKg);
    }
}
