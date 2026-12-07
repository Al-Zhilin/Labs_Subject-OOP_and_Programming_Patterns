package lab.airline;

import lab.airline.booking.BookingFacade;
import lab.airline.booking.IssuedTicket;
import lab.airline.booking.boarding.BoardingPassIssuer;
import lab.airline.booking.boarding.BoardingPassPool;
import lab.airline.booking.payment.InMemoryPaymentGateway;
import lab.airline.fare.EconomyFare;
import lab.airline.flight.Flight;
import lab.airline.flight.Route;
import lab.airline.flight.baggage.OneBagPolicy;
import lab.airline.flight.cabin.CabinLayout;
import lab.airline.flight.cabin.CabinLayoutSource;
import lab.airline.flight.cabin.LazyCabinLayout;
import lab.airline.flight.itinerary.ConnectingRoute;
import lab.airline.flight.itinerary.FlightSegment;
import lab.airline.flight.itinerary.Layover;
import lab.airline.flight.itinerary.RouteSegment;
import lab.airline.flight.source.FlightDetails;
import lab.airline.flight.source.FlightSource;
import lab.airline.flight.source.FlightSourceException;
import lab.airline.flight.source.partner.PartnerBookingSystem;
import lab.airline.flight.source.partner.PartnerFlightSourceAdapter;
import lab.airline.flight.source.search.CachingFlightSearch;
import lab.airline.flight.source.search.LoggingFlightSearch;
import lab.airline.flight.source.search.RetryingFlightSearch;
import lab.airline.schedule.CachedScheduleRepository;
import lab.airline.schedule.Schedule;
import lab.airline.schedule.SchedulePersistence;
import lab.airline.schedule.ScheduleRepository;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class Lab5Demo {

    public static void main(String[] args) {
        var onwardRequests = new AtomicInteger();
        FlightSource source = new PartnerFlightSourceAdapter(demoPartner(onwardRequests));
        showAdapter(source);
        FlightSource search = showSearchDecorators(source, onwardRequests);
        showItinerary(search);
        showBooking();
        showProxies();
    }

    private static PartnerBookingSystem demoPartner(AtomicInteger onwardRequests) {
        return number -> switch (number) {
            case "PT-501" -> new PartnerBookingSystem.Reply(PartnerBookingSystem.SUCCESS,
                    new PartnerBookingSystem.FlightData(
                            number, "AP-202", "AP-101", "2027-01-15 09:30", 155));
            case "PT-502" -> {
                if (onwardRequests.incrementAndGet() == 1) {
                    yield new PartnerBookingSystem.Reply(PartnerBookingSystem.TIMEOUT, null);
                }
                yield new PartnerBookingSystem.Reply(PartnerBookingSystem.SUCCESS,
                        new PartnerBookingSystem.FlightData(
                                number, "AP-101", "AP-303", "2027-01-15 10:55", 180));
            }
            default -> new PartnerBookingSystem.Reply(PartnerBookingSystem.FLIGHT_NOT_FOUND, null);
        };
    }

    private static void showAdapter(FlightSource source) {
        System.out.println("\n=== ЛР5. Задание 1. Адаптер партнёрской системы ===");
        printFlightDetails(source, "PT-501");
        printFlightDetails(source, "PT-999");
    }

    private static void printFlightDetails(FlightSource source, String flightNumber) {
        try {
            FlightDetails flight = source.findByNumber(flightNumber);
            System.out.printf("Рейс %s [%s], вылет %s, момент в UTC %s, длительность %d мин.%n",
                    flight.number(), flight.route(), flight.departure(), flight.departure().toInstant(),
                    flight.duration().toMinutes());
        } catch (FlightSourceException e) {
            System.out.println("Ошибка источника рейсов: " + e.getMessage());
        }
    }

    private static FlightSource showSearchDecorators(FlightSource source, AtomicInteger onwardRequests) {
        System.out.println("\n=== ЛР5. Задание 2. Декораторы поиска ===");
        var outerLog = new ArrayList<String>();
        var innerLog = new ArrayList<String>();
        InstantSource time = InstantSource.system();
        Duration ttl = Duration.ofMinutes(5);
        FlightSource search = new LoggingFlightSearch(
                new CachingFlightSearch(new RetryingFlightSearch(source, 2), time, ttl, 32), outerLog::add);
        FlightSource cacheFirst = new CachingFlightSearch(
                new LoggingFlightSearch(new RetryingFlightSearch(source, 2), innerLog::add), time, ttl, 32);

        search.findByNumber("PT-501");
        search.findByNumber("PT-501");
        cacheFirst.findByNumber("PT-501");
        cacheFirst.findByNumber("PT-501");
        System.out.printf("Два запроса: журнал снаружи записал %d, журнал внутри кеша записал %d.%n",
                outerLog.size(), innerLog.size());
        search.findByNumber("PT-502");
        System.out.printf("PT-502 с таймаутом при первом запросе найден за %d попытки.%n", onwardRequests.get());
        return search;
    }

    private static void showItinerary(FlightSource search) {
        System.out.println("\n=== ЛР5. Задание 3. Компоновщик маршрута ===");
        ConnectingRoute onward = new ConnectingRoute();
        onward.add(new Layover(Duration.ofMinutes(50)));
        onward.add(new FlightSegment(search.findByNumber("PT-502"), new BigDecimal("6200.75")));
        ConnectingRoute trip = new ConnectingRoute();
        trip.add(new FlightSegment(search.findByNumber("PT-501"), new BigDecimal("4800.50")));
        trip.add(onward);

        printTripTotal(trip);
        try {
            onward.add(trip);
        } catch (IllegalArgumentException error) {
            System.out.println("Попытка добавить предка: " + error.getMessage());
        }
    }

    private static void printTripTotal(RouteSegment trip) {
        System.out.printf("SVX → SVO → BER: %d мин. с пересадкой, %s руб.%n",
                trip.duration().toMinutes(), trip.cost().toPlainString());
    }

    private static void showBooking() {
        System.out.println("\n=== ЛР5. Задание 4. Фасад бронирования ===");
        Flight flight = new Flight("SU-501", new Route("SVX", "SVO"), 4, 0, new OneBagPolicy());
        ScheduleRepository schedule = new SchedulePersistence(new Schedule());
        schedule.save(flight);
        var payment = new InMemoryPaymentGateway(10000);
        var booking = new BookingFacade(schedule, new EconomyFare(5000), payment,
                new BoardingPassIssuer(new BoardingPassPool(1)));
        IssuedTicket ticket = booking.book(flight.getNumber(), "Иванов Иван", 1, 25);
        System.out.println(ticket.boardingPass());
        System.out.printf("Оплачено %.0f руб., остаток баланса %.0f руб.%n", ticket.paid(), payment.remainingBalance());
        try {
            booking.book(flight.getNumber(), "Петров Пётр", 2, 25);
        } catch (IllegalStateException error) {
            System.out.println(error.getMessage());
            System.out.printf("Свободные места после отказа: %s, баланс %.0f руб.%n",
                    flight.getFreeSeatNumbers(), payment.remainingBalance());
        }
        System.out.printf("Подсистема напрямую: доплата за 25 кг %.0f руб.%n", flight.getBaggageSurcharge(25));
    }

    private static void showProxies() {
        System.out.println("\n=== ЛР5. Задание 5. Заместители ===");
        var layoutLoads = new AtomicInteger();
        CabinLayoutSource layout = new LazyCabinLayout(() -> {
            layoutLoads.incrementAndGet();
            return new CabinLayout("SU-501", List.of(List.of("1A", "1B"), List.of("2A", "2B")));
        });
        System.out.printf("До запроса схемы загрузок: %d.%n", layoutLoads.get());
        System.out.printf("Схема %s: %s.%n", layout.load().flightNumber(), layout.load().rows());
        System.out.printf("После двух запросов схемы загрузок: %d.%n", layoutLoads.get());

        var source = new CountingSchedule();
        source.save(new Flight("SU-501", new Route("SVX", "SVO"), 4));
        var time = new AtomicReference<>(Instant.EPOCH);
        ScheduleRepository cached = new CachedScheduleRepository(source, time::get, 128);
        int withoutCache = measureScheduleReads(source, source);
        int withCache = measureScheduleReads(source, cached);
        System.out.printf("Три чтения расписания: источник вызван %d раза без кеша, %d раз с кешем.%n",
                withoutCache, withCache);
        time.set(Instant.EPOCH.plus(Duration.ofDays(1)));
        cached.findAll();
        System.out.printf("Через 24 часа вызовов источника с кешем стало %d.%n", source.reads - withoutCache);
    }

    private static int measureScheduleReads(CountingSchedule source, ScheduleRepository repository) {
        int readsBefore = source.reads;
        for (int request = 0; request < 3; request++) {
            repository.findAll();
        }
        return source.reads - readsBefore;
    }

    private static class CountingSchedule extends SchedulePersistence {

        private int reads;

        CountingSchedule() {
            super(new Schedule());
        }

        @Override
        public List<Flight> findAll() {
            reads++;
            return super.findAll();
        }
    }
}
