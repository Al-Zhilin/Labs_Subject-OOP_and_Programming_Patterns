package lab.airline;

import lab.airline.booking.BookingFacade;
import lab.airline.booking.boarding.BoardingPassIssuer;
import lab.airline.booking.boarding.BoardingPassPool;
import lab.airline.booking.checkout.BaggageLimit;
import lab.airline.booking.checkout.BaggageLimitCheck;
import lab.airline.booking.checkout.BookingPayment;
import lab.airline.booking.checkout.BookingPipeline;
import lab.airline.booking.checkout.BookingRequest;
import lab.airline.booking.checkout.BookingResult;
import lab.airline.booking.checkout.PassengerDetails;
import lab.airline.booking.checkout.PassengerDocumentsCheck;
import lab.airline.booking.checkout.SeatAvailabilityCheck;
import lab.airline.booking.edit.AddBaggageCommand;
import lab.airline.booking.edit.BookingDraft;
import lab.airline.booking.edit.BookingEditSession;
import lab.airline.booking.edit.CancelBookingCommand;
import lab.airline.booking.edit.ChangeFareCommand;
import lab.airline.booking.edit.SelectSeatCommand;
import lab.airline.booking.notifications.PassengerNotifications;
import lab.airline.booking.payment.InMemoryPaymentGateway;
import lab.airline.events.EventBus;
import lab.airline.fare.BusinessFare;
import lab.airline.fare.EconomyFare;
import lab.airline.flight.Flight;
import lab.airline.flight.Route;
import lab.airline.flight.baggage.OneBagPolicy;
import lab.airline.flight.connection.ConnectionRecalculator;
import lab.airline.flight.connection.ConnectionRecalculator.Connection;
import lab.airline.flight.lifecycle.FlightStatusChanged;
import lab.airline.presentation.DepartureBoard;
import lab.airline.presentation.booking.BookingFormMediator;
import lab.airline.schedule.Schedule;
import lab.airline.schedule.SchedulePersistence;

import java.util.List;
import java.util.Map;

public class Lab7Demo {
    public static void main(String[] args) {
        showFlightEvents();
        showBooking();
        showMemento();
    }

    private static void showFlightEvents() {
        System.out.println("\n=== ЛР7. Задание 1. Наблюдатель ===");
        var incoming = new Flight("SU-701", new Route("SVX", "SVO"), 5);
        var outgoing = new Flight("SU-702", new Route("SVO", "LED"), 5);
        var pair = new Connection(incoming.getNumber(), outgoing.getNumber());
        var board = new DepartureBoard(row -> System.out.println("Табло: " + row));
        var messages = new PassengerNotifications(Map.of(incoming.getNumber(), List.of("Анна")),
                (passenger, event) ->
                        System.out.println("Уведомление для " + passenger + ": " + event.current()));
        var connections = new ConnectionRecalculator(List.of(pair));

        try (var incomingBoard = incoming.subscribeToStatus(board);
             var outgoingBoard = outgoing.subscribeToStatus(board);
             var passengerMessages = incoming.subscribeToStatus(messages)) {
            try (var incomingConnection = incoming.subscribeToStatus(connections);
                 var outgoingConnection = outgoing.subscribeToStatus(connections)) {
                incoming.openCheckIn();
                outgoing.openCheckIn();
                outgoing.startBoarding();
                System.out.println("Стыковка при прямой подписке: " + connections.statuses().get(pair));
            }

            System.out.println("\n=== ЛР7. Задание 2. Событийная шина ===");
            var bus = new EventBus();
            try (var busConnection = bus.subscribe(FlightStatusChanged.class, connections);
                 var incomingEvents = incoming.subscribeToStatus(bus::publish);
                 var outgoingEvents = outgoing.subscribeToStatus(bus::publish)) {
                incoming.cancel();
                System.out.println("Стыковка после события через шину: " + connections.statuses().get(pair));
            }
        }
    }

    private static void showBooking() {
        System.out.println("\n=== ЛР7. Задание 3. Посредник формы ===");
        var flight = new Flight("SU-703", new Route("SVX", "SVO"), 4, 1, new OneBagPolicy());
        var schedule = new SchedulePersistence(new Schedule());
        schedule.save(flight);
        var fare = new EconomyFare(5000);
        var baggageLimit = new BaggageLimit(32);
        var account = new InMemoryPaymentGateway(10000);
        var facade = new BookingFacade(schedule, fare, account, new BoardingPassIssuer(new BoardingPassPool(1)));
        var pipeline = new BookingPipeline(List.of(
                new SeatAvailabilityCheck(schedule), new PassengerDocumentsCheck(), new BaggageLimitCheck(baggageLimit)),
                new BookingPayment(facade));
        var passenger = new PassengerDetails("Анна", "AB123456");

        try (var form = new BookingFormMediator(fare, baggageLimit, pipeline)) {
            form.flight().edit(flight);
            System.out.println("Доступные места: " + form.availableSeats());
            form.seat().edit(1);
            System.out.println("После попытки выбрать занятое место: " + form.seat().value());
            form.passenger().edit(passenger);
            form.seat().edit(2);
            System.out.printf("Цена без дополнительного багажа: %.0f руб.%n", form.quotedPrice().orElseThrow());
            form.baggage().edit(25.0);
            System.out.printf("Цена с 25 кг: %.0f руб., кнопка оплаты активна: %s.%n",
                    form.quotedPrice().orElseThrow(), form.payment().isEnabled());

            System.out.println("\n=== ЛР7. Задание 4. Цепочка обязанностей ===");
            printResult(pipeline.handle(new BookingRequest(flight.getNumber(), passenger, 1, 0)));
            printResult(pipeline.handle(new BookingRequest(flight.getNumber(), new PassengerDetails("Анна", "BAD"), 2, 0)));
            printResult(pipeline.handle(new BookingRequest(flight.getNumber(), passenger, 2, 33)));
            printResult(form.payment().press());
            printResult(pipeline.handle(new BookingRequest(flight.getNumber(), passenger, 3, 25)));
            System.out.printf("Свободные места после отказа: %s, остаток баланса %.0f руб.%n",
                    flight.getFreeSeatNumbers(), account.remainingBalance());
        }
    }

    private static void printResult(BookingResult result) {
        switch (result) {
            case BookingResult.Rejected rejection -> System.out.println("Отказ: " + rejection.reason());
            case BookingResult.Success success -> System.out.println(success.ticket().boardingPass());
        }
    }

    private static void showMemento() {
        System.out.println("\n=== ЛР7. Задание 5. Хранитель ===");
        var flight = new Flight("SU-704", new Route("SVX", "SVO"), 5);
        var draft = new BookingDraft(flight, "Анна", new EconomyFare(5000));
        new SelectSeatCommand(draft, 2).execute();
        new AddBaggageCommand(draft, 10).execute();
        System.out.println("Перед редактированием: " + draft.snapshot());

        try (var session = new BookingEditSession(draft)) {
            new SelectSeatCommand(draft, 3).execute();
            new AddBaggageCommand(draft, 15).execute();
            new ChangeFareCommand(draft, new BusinessFare(6200)).execute();
            new CancelBookingCommand(draft).execute();
            System.out.println("После серии изменений: " + draft.snapshot());
        }
        System.out.println("После отказа от изменений: " + draft.snapshot());
    }
}
