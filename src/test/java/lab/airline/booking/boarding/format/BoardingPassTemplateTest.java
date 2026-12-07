package lab.airline.booking.boarding.format;

import lab.airline.booking.BookingBuilder;
import lab.airline.flight.Flight;
import lab.airline.flight.Route;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.lang.reflect.Modifier;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.spy;

class BoardingPassTemplateTest {
    @Test
    void оба_наследника_собирают_секции_в_одном_порядке() {
        var domesticTemplate = spy(new DomesticBoardingPassTemplate());
        var internationalTemplate = spy(new InternationalBoardingPassTemplate());
        var domesticData = data("SVX", "");
        var internationalData = data("IST", "TEST123456");
        var domestic = domesticTemplate.format(domesticData);
        var international = internationalTemplate.format(internationalData);
        var order = List.of("Рейс", "Пассажир", "Штрихкод", "Служебная информация");

        assertStepOrder(domesticTemplate, domesticData);
        assertStepOrder(internationalTemplate, internationalData);
        assertEquals(order, headings(domestic));
        assertEquals(order, headings(international));
        assertEquals("выход A1", domestic.serviceInfo());
        assertEquals("выход A1 | паспортный контроль", international.serviceInfo());
        assertEquals("Анна | место 2 | паспорт ****3456", international.passenger());
        assertEquals("DOM|SU-604|2", domestic.barcode());
        assertEquals("INT|SU-604|2", international.barcode());
    }

    @Test
    void шаблонный_метод_защищён_от_переопределения() throws NoSuchMethodException {
        var format = BoardingPassTemplate.class.getMethod("format", BoardingPassData.class);
        assertTrue(Modifier.isFinal(format.getModifiers()));
    }

    @Test
    void международный_талон_без_паспорта_отклоняется() {
        var template = new InternationalBoardingPassTemplate();
        assertThrows(IllegalArgumentException.class, () -> template.format(data("IST", "")));
    }

    private static BoardingPassData data(String destination, String passport) {
        var flight = new Flight("SU-604", new Route("SVO", destination), 8);
        var booking = new BookingBuilder().flight(flight).passenger("Анна").seat(2).build();
        return new BoardingPassData(booking, "A1", passport);
    }

    private static List<String> headings(BoardingPassDocument document) {
        return document.asText().lines().map(line -> line.substring(0, line.indexOf(':'))).toList();
    }

    private static void assertStepOrder(BoardingPassTemplate template, BoardingPassData data) {
        InOrder order = inOrder(template);
        order.verify(template).flight(data);
        order.verify(template).passenger(data);
        order.verify(template).barcode(data);
        order.verify(template).serviceInfo(data);
    }
}
