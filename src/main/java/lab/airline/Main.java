package lab.airline;

import lab.airline.booking.Booking;
import lab.airline.booking.BookingBuilder;
import lab.airline.booking.BookingService;
import lab.airline.booking.JavaRandomSource;
import lab.airline.booking.MealType;
import lab.airline.booking.SystemTimeSource;
import lab.airline.fare.ComposedFare;
import lab.airline.fare.DefaultFareFactory;
import lab.airline.fare.EconomyFare;
import lab.airline.fare.Fare;
import lab.airline.fare.FareFactory;
import lab.airline.fare.PremiumEconomyFare;
import lab.airline.fare.ServiceClass;
import lab.airline.fare.exchange.FreeExchange;
import lab.airline.fare.pricing.FareRules;
import lab.airline.fare.pricing.StandardFareRules;
import lab.airline.fare.pricing.TicketPriceService;
import lab.airline.fare.refund.FullRefund;
import lab.airline.flight.Flight;
import lab.airline.flight.Route;
import lab.airline.flight.baggage.NoBaggagePolicy;
import lab.airline.flight.baggage.OneBagPolicy;
import lab.airline.flight.baggage.TwoBagsPolicy;
import lab.airline.flight.source.FlightDetails;
import lab.airline.flight.source.FlightSource;
import lab.airline.flight.source.FlightSourceException;
import lab.airline.flight.source.partner.PartnerBookingSystem;
import lab.airline.flight.source.partner.PartnerFlightSourceAdapter;
import lab.airline.schedule.Schedule;
import lab.airline.schedule.SchedulePersistence;

import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        // ================= 1. Корректные операции =================
        System.out.println("=== 1. Корректные операции ===");

        Route krasnodarMoscow = new Route("Краснодар", "Москва");
        Flight f1 = new Flight("SU-1001", krasnodarMoscow, 180, 100);          // полный конструктор
        System.out.println("Создан: " + f1);
        System.out.println("Счётчик рейсов: " + Flight.getFlightsCount());

        Flight f2 = new Flight("SU-1002", new Route("Москва", "Санкт-Петербург"), 150); // упрощённый
        System.out.println("Создан: " + f2);
        System.out.println("Счётчик рейсов: " + Flight.getFlightsCount());

        Flight f3 = new Flight("S7-2003", new Route("Краснодар", "Казань"), 120, 120);
        Flight f4 = new Flight("DP-3004", new Route("Сочи", "Екатеринбург"), 200, 50);
        System.out.println("Счётчик общий для всех объектов: создано " + Flight.getFlightsCount()
                + " рейса (по одному счётчику на весь класс)");

        // В расписании начальная ёмкость 2, поэтому на третьем рейсе массив вырастет
        Schedule schedule = new Schedule();
        System.out.println("Добавлен SU-1001: " + schedule.addFlight(f1));
        System.out.println("Добавлен SU-1002: " + schedule.addFlight(f2));
        System.out.println("Добавлен S7-2003: " + schedule.addFlight(f3));
        System.out.println("Добавлен DP-3004: " + schedule.addFlight(f4));
        System.out.println("Повторное добавление SU-1001: " + schedule.addFlight(f1) + " (дубликат)");
        System.out.println("Рейсов в расписании: " + schedule.getCount());

        f2.sellTicket();        // перегрузка без параметра: 1 билет
        f2.sellTicket(5);       // перегрузка с параметром: 5 билетов
        System.out.println("После продажи 1 + 5 билетов: " + f2);

        System.out.println("Продажа 20 билетов на SU-1001: " + schedule.sellTickets("SU-1001", 20));
        System.out.println("Продажа на несуществующий XX-000: " + schedule.sellTickets("XX-000", 1));
        System.out.println("Состояние SU-1001: " + f1);

        System.out.println("Полностью заполненные рейсы:");
        for (Flight f : schedule.getFullFlights()) {
            System.out.println("  " + f);
        }
        System.out.printf("Средняя загрузка по расписанию: %.1f%%%n", schedule.getAverageLoadPercent());

        // ================= 2. Попытки нарушить правила =================
        System.out.println();
        System.out.println("=== 2. Некорректные попытки ===");

        // 2.1 Продать больше, чем свободно
        System.out.println("[1] Продать 1000 билетов на " + f1.getNumber());
        try {
            f1.sellTicket(1000);
            System.out.println("  ОШИБКА: нарушение не обработалось!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("  Обработано исключение: " + e.getMessage());
        }
        System.out.println("  Состояние: " + f1);

        // 2.2 Рейс, где вылет равен назначению (исключение бросает Route)
        System.out.println("[2] Создать рейс Краснодар -> Краснодар");
        int before = Flight.getFlightsCount();
        try {
            Flight bad = new Flight("SU-9999", new Route("Краснодар", "Краснодар"), 100);
            System.out.println("  ОШИБКА: нарушение не обработалось! " + bad);
        } catch (IllegalArgumentException e) {
            System.out.println("  Обработано исключение: " + e.getMessage());
        }
        System.out.println("  Счётчик рейсов не изменился: " + before + " -> "
                + Flight.getFlightsCount() + "; в расписании рейсов: " + schedule.getCount());

        // 2.3 Продать -3 билета
        System.out.println("[3] Продать -3 билета на " + f1.getNumber());
        try {
            f1.sellTicket(-3);
            System.out.println("  ОШИБКА: нарушение не обработалось!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("  Обработано исключение: " + e.getMessage());
        }
        System.out.println("  Состояние: " + f1);

        // 2.4 Дополнительные проверки конструктора Flight
        System.out.println("[4] Создать рейс, где продано больше, чем всего мест (300 из 100)");
        try {
            new Flight("SU-8888", new Route("Сочи", "Москва"), 100, 300);
            System.out.println("  ОШИБКА: нарушение не обработалось!");
        } catch (IllegalArgumentException e) {
            System.out.println("  Обработано исключение: " + e.getMessage());
        }
        System.out.println("  Счётчик рейсов: " + Flight.getFlightsCount());

        System.out.println("[5] Создать рейс с пустым номером");
        try {
            new Flight("   ", new Route("Сочи", "Москва"), 100);
            System.out.println("  ОШИБКА: нарушение не обработалось!");
        } catch (IllegalArgumentException e) {
            System.out.println("  Обработано исключение: " + e.getMessage());
        }
        System.out.println("  Счётчик рейсов: " + Flight.getFlightsCount());

        System.out.println("[6] Создать рейс на " + (Flight.MAX_SEATS + 1) + " мест (MAX_SEATS = "
                + Flight.MAX_SEATS + ")");
        try {
            new Flight("SU-7777", new Route("Сочи", "Москва"), Flight.MAX_SEATS + 1);
            System.out.println("  ОШИБКА: нарушение не обработалось!");
        } catch (IllegalArgumentException e) {
            System.out.println("  Обработано исключение: " + e.getMessage());
        }
        System.out.println("  Счётчик рейсов: " + Flight.getFlightsCount());

        // 2.5 Продажа через расписание: рейс есть, но билетов не хватает
        System.out.println("[7] Продать 500 билетов через расписание на SU-1002");
        try {
            schedule.sellTickets("SU-1002", 500);
            System.out.println("  ОШИБКА: нарушение не обработалось!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("  Обработано исключение: " + e.getMessage());
        }
        System.out.println("  Состояние: " + f2);

        // ================= 3. Неизменяемый Route (задание 5) =================
        System.out.println();
        System.out.println("=== 3. Неизменяемость Route ===");

        Route r = f1.getRoute();                       // получили маршрут геттером
        System.out.println("Маршрут, полученный геттером: " + r);

        // r.departure = "Москва";       // НЕ КОМПИЛИРУЕТСЯ: поле private final
        // r.setDeparture("Москва");     // НЕ КОМПИЛИРУЕТСЯ: такого метода нет

        Route changed = r.withDestination("Сочи");     // «правка» = новый объект
        System.out.println("«Изменённый» маршрут (новый объект): " + changed);
        System.out.println("Маршрут рейса после «правки»: " + f1.getRoute());
        System.out.println("Это один и тот же объект? " + (changed == f1.getRoute()));

        System.out.println("Попытка сделать маршрут с пустым пунктом назначения:");
        try {
            r.withDestination("  ");
            System.out.println("  ОШИБКА: нарушение не обработалось!");
        } catch (IllegalArgumentException e) {
            System.out.println("  Обработано исключение: " + e.getMessage());
        }
        System.out.println("  Маршрут рейса по-прежнему: " + f1.getRoute());

        // ================= 4. Защита внутреннего хранилища =================
        System.out.println();
        System.out.println("=== 4. Контейнер не отдаёт внутренний массив ===");

        Flight[] copy = schedule.getFlights();
        System.out.println("Получена копия списка, рейсов в ней: " + copy.length);
        copy[0] = null;                                // портим КОПИЮ
        System.out.println("Подменили copy[0] на null. Рейсов в расписании: " + schedule.getCount()
                + ", SU-1001 по-прежнему находится: " + (schedule.findByNumber("SU-1001") != null));

        // ================= ЛР2. Места, тарифы, багаж =================
        System.out.println();
        System.out.println("=== ЛР2. Сборка объектов (единственное место, где названы конкретные классы) ===");

        Flight sochi = new Flight("SU-5005", new Route("Краснодар", "Сочи"), 100, 0, new OneBagPolicy());
        Flight kazan = new Flight("S7-6006", new Route("Москва", "Казань"), 100, 0, new TwoBagsPolicy());
        Flight noBag = new Flight("DP-7007", new Route("Сочи", "Москва"), 100, 0, new NoBaggagePolicy());
        Flight[] flights = {sochi, kazan, noBag};

        FareFactory fareFactory = new DefaultFareFactory();
        List<Fare> fares = new ArrayList<>();
        fares.add(fareFactory.create("Эконом", 5000));
        fares.add(fareFactory.create("Бизнес", 5000));
        fares.add(fareFactory.create("Чартер", 5000));
        fares.add(new PremiumEconomyFare(5000));
        fares.add(new ComposedFare("Бизнес-гибкий", 5000, new ServiceClass("Бизнес", 2.5),
                new FullRefund(), new FreeExchange()));

        System.out.println("--- Цена с багажом 30 кг на разных рейсах ---");
        for (Flight f : flights) {
            printPrices(f, fares, 30);
        }

        System.out.println("--- Возврат и обмен: билет оплачен по цене тарифа, отказ за 5 дней и за 0 дней ---");
        printRefunds(fares, sochi);

        System.out.println("--- Защита данных ---");
        try {
            new EconomyFare(-100);
        } catch (IllegalArgumentException e) {
            System.out.println("Тариф с отрицательной ценой: " + e.getMessage());
        }
        try {
            fares.get(0).refundAmount(1000, -1);
        } catch (IllegalArgumentException e) {
            System.out.println("Возврат за -1 день: " + e.getMessage());
        }
        try {
            sochi.getBaggageSurcharge(-5);
        } catch (IllegalArgumentException e) {
            System.out.println("Отрицательный вес багажа: " + e.getMessage());
        }
        sochi.sellTicket(3);
        System.out.println("Места создаются вместе с рейсом, продано по местам: " + sochi);

        // ================= ЛР3. Сервис с внедрёнными зависимостями =================
        System.out.println();
        System.out.println("=== ЛР3. Бронирование (реальные источники времени и случайности создаются только здесь) ===");

        BookingService booking = new BookingService(
                new SystemTimeSource(), new JavaRandomSource(), new SchedulePersistence(new Schedule()));
        Flight tomorrow = new Flight("SU-8001", new Route("Москва", "Сочи"), 100, 0,
                new OneBagPolicy(), java.time.LocalDate.now().plusDays(1));
        booking.addToSchedule(tomorrow);
        booking.sellTickets("SU-8001", 2);
        System.out.println("Сбор за позднее бронирование (вылет завтра, билет 5000): "
                + booking.lateBookingFee(tomorrow, 5000));
        System.out.println("Случайное место: " + booking.assignRandomSeat(tomorrow));

        // ================= ЛР4. Правила тарифов вместо одиночки =================
        System.out.println();
        System.out.println("=== ЛР4. Точка сборки: правила тарифов создаются здесь один раз ===");

        FareRules fareRules = new StandardFareRules();
        TicketPriceService priceService = new TicketPriceService(fareRules);
        System.out.println("Цена бизнес-билета (база 5000, багаж 30 кг): "
                + priceService.price("Бизнес", 5000, tomorrow, 30));

        Booking reservation = new BookingBuilder()
                .flight(tomorrow)
                .passenger("Иванов Иван")
                .seat(tomorrow.getFreeSeatNumbers().getFirst())
                .baggageKg(25)
                .meal(MealType.VEGETARIAN)
                .insured(true)
                .build();
        System.out.println(reservation);
        try {
            new BookingBuilder().flight(tomorrow).passenger("Иванов Иван").build();
        } catch (IllegalStateException e) {
            System.out.println("Бронирование без места: " + e.getMessage());
        }

        System.out.println();
        System.out.println("=== ЛР5. Адаптер системы бронирования партнёра ===");
        PartnerBookingSystem partner = flightNumber -> {
            if ("PT-501".equals(flightNumber)) {
                var data = new PartnerBookingSystem.FlightData(
                        flightNumber, "AP-202", "AP-101", "2027-01-15 09:30", 155);
                return new PartnerBookingSystem.Reply(PartnerBookingSystem.SUCCESS, data);
            }
            return new PartnerBookingSystem.Reply(PartnerBookingSystem.FLIGHT_NOT_FOUND, null);
        };
        FlightSource flightSource = new PartnerFlightSourceAdapter(partner);
        printFlightDetails(flightSource, "PT-501");
        printFlightDetails(flightSource, "PT-999");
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

    /** Клиентский код: знает только Fare и Flight, какой именно тариф и правило багажа - не знает. */
    private static void printPrices(Flight flight, List<Fare> fares, double baggageKg) {
        System.out.println("Рейс " + flight.getNumber() + ":");
        for (Fare fare : fares) {
            System.out.printf("  %-14s %.2f руб.%n", fare.getName(), fare.calculatePrice(flight, baggageKg));
        }
    }

    private static void printRefunds(List<Fare> fares, Flight flight) {
        for (Fare fare : fares) {
            double paid = fare.calculatePrice(flight, 0);
            System.out.printf("  %-14s оплачено %.2f; возврат за 5 дн.: %.2f, за 0 дн.: %.2f; обмен: %.2f%n",
                    fare.getName(), paid, fare.refundAmount(paid, 5), fare.refundAmount(paid, 0),
                    fare.exchangeCost(paid, 5));
        }
    }
}
