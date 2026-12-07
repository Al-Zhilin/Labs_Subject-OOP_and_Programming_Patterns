package lab.airline.fare.pricing;

import lab.airline.fare.EconomyFare;
import lab.airline.flight.Flight;
import lab.airline.flight.Route;
import lab.airline.flight.baggage.OneBagPolicy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TicketPricingStrategyTest {
    @Test
    void один_рейс_даёт_разные_цены_при_замене_стратегии() {
        Flight flight = new Flight("SU-600", new Route("SVX", "SVO"), 100, 80,
                new OneBagPolicy(), null, new BasicTicketPricing());
        var fare = new EconomyFare(5000);
        var pricing = new TicketPriceService(new StandardFareRules());
        assertEquals(6200, fare.calculatePrice(flight, 25), 1e-9);

        flight.setPricingStrategy(new DynamicTicketPricing());
        assertEquals(7700, fare.calculatePrice(flight, 25), 1e-9);

        flight.setPricingStrategy(new PromotionalTicketPricing(0.20));
        assertEquals(5200, fare.calculatePrice(flight, 25), 1e-9);
        assertEquals(5200, pricing.price("Эконом", 5000, flight, 25), 1e-9);
        assertEquals(80, flight.getSoldSeats());
    }

    @ParameterizedTest
    @CsvSource({"49, 1000", "50, 1150", "79, 1150", "80, 1300"})
    void динамическая_цена_использует_текущую_загрузку(int sold, double expected) {
        Flight flight = new Flight("SU-601", new Route("SVX", "SVO"), 100, sold);
        flight.setPricingStrategy(new DynamicTicketPricing());

        assertEquals(expected, flight.priceForFare(1000), 1e-9);
    }
}
