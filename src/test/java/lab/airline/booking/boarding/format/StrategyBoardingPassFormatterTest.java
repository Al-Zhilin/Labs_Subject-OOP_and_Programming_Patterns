package lab.airline.booking.boarding.format;

import lab.airline.booking.BookingBuilder;
import lab.airline.flight.Flight;
import lab.airline.flight.Route;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StrategyBoardingPassFormatterTest {
    @Test
    void один_форматтер_даёт_те_же_талоны_что_и_два_шаблона() {
        var domesticData = data("SVX", "");
        var internationalData = data("IST", "TEST123456");
        var formatter = new StrategyBoardingPassFormatter(new DomesticPassStyle(), BoardingPassBarcode.prefixed("DOM"));

        assertEquals(new DomesticBoardingPassTemplate().format(domesticData), formatter.format(domesticData));

        formatter.setTextStyle(new InternationalPassStyle());
        formatter.setBarcode(BoardingPassBarcode.prefixed("INT"));
        assertEquals(new InternationalBoardingPassTemplate().format(internationalData), formatter.format(internationalData));
        assertThrows(IllegalArgumentException.class, () -> formatter.format(domesticData));
    }

    @Test
    void стиль_мобильного_талона_и_штрихкод_меняются_независимо() {
        var data = data("SVX", "");
        var formatter = new StrategyBoardingPassFormatter(new DomesticPassStyle(), BoardingPassBarcode.prefixed("DOM"));
        var original = formatter.format(data);

        formatter.setTextStyle(new MobilePassStyle());
        var mobile = formatter.format(data);
        assertEquals(original.barcode(), mobile.barcode());
        assertTrue(mobile.serviceInfo().contains("на экране телефона"));

        formatter.setBarcode(BoardingPassBarcode.prefixed("MOB"));
        var withMobileBarcode = formatter.format(data);
        assertEquals(mobile.flight(), withMobileBarcode.flight());
        assertEquals(mobile.passenger(), withMobileBarcode.passenger());
        assertEquals(mobile.serviceInfo(), withMobileBarcode.serviceInfo());
        assertEquals("MOB|SU-605|2", withMobileBarcode.barcode());
    }

    private static BoardingPassData data(String destination, String passport) {
        var flight = new Flight("SU-605", new Route("SVO", destination), 8);
        var booking = new BookingBuilder().flight(flight).passenger("Анна").seat(2).build();
        return new BoardingPassData(booking, "A1", passport);
    }
}
