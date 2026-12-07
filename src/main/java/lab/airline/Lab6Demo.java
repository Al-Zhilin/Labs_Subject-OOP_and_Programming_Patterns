package lab.airline;

import lab.airline.booking.Booking;
import lab.airline.booking.BookingBuilder;
import lab.airline.booking.boarding.format.BoardingPassBarcode;
import lab.airline.booking.boarding.format.BoardingPassData;
import lab.airline.booking.boarding.format.DomesticBoardingPassTemplate;
import lab.airline.booking.boarding.format.DomesticPassStyle;
import lab.airline.booking.boarding.format.InternationalBoardingPassTemplate;
import lab.airline.booking.boarding.format.InternationalPassStyle;
import lab.airline.booking.boarding.format.MobilePassStyle;
import lab.airline.booking.boarding.format.StrategyBoardingPassFormatter;
import lab.airline.booking.edit.AddBaggageCommand;
import lab.airline.booking.edit.BookingCommandHistory;
import lab.airline.booking.edit.BookingDraft;
import lab.airline.booking.edit.CancelBookingCommand;
import lab.airline.booking.edit.ChangeFareCommand;
import lab.airline.booking.edit.CompositeBookingCommand;
import lab.airline.booking.edit.SelectSeatCommand;
import lab.airline.fare.BusinessFare;
import lab.airline.fare.EconomyFare;
import lab.airline.fare.pricing.BasicTicketPricing;
import lab.airline.fare.pricing.DynamicTicketPricing;
import lab.airline.fare.pricing.PromotionalTicketPricing;
import lab.airline.flight.Flight;
import lab.airline.flight.Route;
import lab.airline.flight.baggage.NoBaggagePolicy;

import java.time.LocalDate;
import java.util.List;

public class Lab6Demo {
    public static void main(String[] args) {
        showPricing();
        showLifecycle();
        Booking domestic = showCommands();
        showPassFormats(domestic);
    }

    private static void showPricing() {
        System.out.println("\n=== ЛР6. Задание 1. Стратегия цены ===");
        var flight = new Flight("SU-601", new Route("SVX", "SVO"), 100, 80,
                new NoBaggagePolicy(), LocalDate.of(2027, 1, 15), new BasicTicketPricing());
        var fare = new EconomyFare(5000);
        System.out.printf("Рейс %s, загрузка %.0f%%, базовая цена %.0f руб.%n",
                flight.getNumber(), flight.getLoadPercent(), fare.calculatePrice(flight, 0));
        flight.setPricingStrategy(new DynamicTicketPricing());
        System.out.printf("Динамическая цена того же рейса %.0f руб.%n", fare.calculatePrice(flight, 0));
        flight.setPricingStrategy(new PromotionalTicketPricing(0.20));
        System.out.printf("Акционная цена того же рейса %.0f руб.%n", fare.calculatePrice(flight, 0));
    }

    private static void showLifecycle() {
        System.out.println("\n=== ЛР6. Задание 2. Состояние рейса ===");
        var flight = new Flight("SU-602", new Route("SVO", "LED"), 10);
        System.out.println(flight.status());
        flight.openCheckIn();
        flight.sellTicket();
        System.out.printf("%s: продано мест %d%n", flight.status(), flight.getSoldSeats());
        flight.startBoarding();
        try {
            flight.sellTicket();
        } catch (IllegalStateException error) {
            System.out.println(error.getMessage());
        }
        flight.depart();
        System.out.println(flight.status());
        flight.arrive();
        System.out.println(flight.status());
        var cancelled = new Flight("SU-603", new Route("SVO", "LED"), 10);
        cancelled.cancel();
        System.out.println(cancelled.status());
    }

    private static Booking showCommands() {
        System.out.println("\n=== ЛР6. Задание 3. Команды бронирования ===");
        var flight = new Flight("SU-604", new Route("SVX", "SVO"), 10);
        var draft = new BookingDraft(flight, "Анна", new EconomyFare(5000));
        var history = new BookingCommandHistory(10);
        history.execute(new CompositeBookingCommand(List.of(new SelectSeatCommand(draft, 3),
                new AddBaggageCommand(draft, 25), new ChangeFareCommand(draft, new BusinessFare(5000)))));
        System.out.println("После макрокоманды: " + draft.snapshot());
        history.execute(new CancelBookingCommand(draft));
        System.out.println("Отмена брони: " + draft.snapshot().cancelled());
        history.undoLast();
        System.out.println("После отмены команды отмены: " + draft.snapshot());
        Booking booking = draft.toBooking();
        history.undoLast();
        System.out.println("После отмены макрокоманды: " + draft.snapshot());
        return booking;
    }

    private static void showPassFormats(Booking domesticBooking) {
        var internationalFlight = new Flight("SU-605", new Route("SVO", "IST"), 10);
        Booking internationalBooking = new BookingBuilder().flight(internationalFlight).passenger("Анна").seat(4).build();
        var domesticData = new BoardingPassData(domesticBooking, "A1");
        var internationalData = new BoardingPassData(internationalBooking, "B2", "TEST123456");
        System.out.println("\n=== ЛР6. Задание 4. Шаблонный метод ===");
        var domestic = new DomesticBoardingPassTemplate().format(domesticData);
        var international = new InternationalBoardingPassTemplate().format(internationalData);
        System.out.println(domestic.asText());
        System.out.println();
        System.out.println(international.asText());

        System.out.println("\n=== ЛР6. Задание 5. Стратегии форматирования ===");
        var formatter = new StrategyBoardingPassFormatter(new DomesticPassStyle(), BoardingPassBarcode.prefixed("DOM"));
        System.out.println("Внутренний талон совпал с шаблонным: " + domestic.equals(formatter.format(domesticData)));
        formatter.setTextStyle(new InternationalPassStyle());
        formatter.setBarcode(BoardingPassBarcode.prefixed("INT"));
        System.out.println("Международный талон совпал с шаблонным: "
                + international.equals(formatter.format(internationalData)));
        formatter.setTextStyle(new MobilePassStyle());
        formatter.setBarcode(BoardingPassBarcode.prefixed("MOB"));
        System.out.println(formatter.format(domesticData).asText());
    }
}
