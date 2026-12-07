package lab.airline.flight;

import lab.airline.events.ListenerRegistry;
import lab.airline.events.Subscription;
import lab.airline.fare.pricing.BasicTicketPricing;
import lab.airline.fare.pricing.TicketPricingStrategy;
import lab.airline.flight.baggage.BaggagePolicy;
import lab.airline.flight.baggage.NoBaggagePolicy;
import lab.airline.flight.lifecycle.FlightState;
import lab.airline.flight.lifecycle.FlightStatus;
import lab.airline.flight.lifecycle.FlightStatusChanged;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class Flight {

    // ---------- Статические члены (задание 2) ----------

    /** Максимально допустимое число мест на одном рейсе. */
    public static final int MAX_SEATS = 850;

    /** Сколько рейсов создано. Общее для ВСЕХ объектов класса. */
    private static int flightsCount = 0;

    // ---------- Поля объекта: все private ----------

    private final String number;     // final: задаётся один раз
    private final Route route;       // Route неизменяем, поэтому final + геттер безопасны
    private final Seat[] seats;      // композиция: места создаются здесь и наружу не отдаются
    private final BaggagePolicy baggagePolicy;   // правило багажа приходит извне
    private final LocalDate departureDate;       // дата вылета; null - дата не назначена
    private TicketPricingStrategy pricingStrategy;
    private FlightState state = FlightState.scheduled();
    private final ListenerRegistry<FlightStatusChanged> statusChanges = new ListenerRegistry<>();

    // ---------- Конструкторы ----------

    public Flight(String number, Route route, int totalSeats, int soldSeats) {
        this(number, route, totalSeats, soldSeats, new NoBaggagePolicy());
    }

    public Flight(String number, Route route, int totalSeats, int soldSeats,
                  BaggagePolicy baggagePolicy) {
        this(number, route, totalSeats, soldSeats, baggagePolicy, null);
    }

    public Flight(String number, Route route, int totalSeats, int soldSeats,
                  BaggagePolicy baggagePolicy, LocalDate departureDate) {
        this(number, route, totalSeats, soldSeats, baggagePolicy, departureDate, new BasicTicketPricing());
    }

    public Flight(String number, Route route, int totalSeats, int soldSeats,
                  BaggagePolicy baggagePolicy, LocalDate departureDate, TicketPricingStrategy pricingStrategy) {
        if (number == null || number.isBlank()) {
            throw new IllegalArgumentException("Номер рейса не может быть пустым");
        }
        if (route == null) {
            throw new IllegalArgumentException("Маршрут рейса не задан");
        }
        if (totalSeats < 1 || totalSeats > MAX_SEATS) {
            throw new IllegalArgumentException(
                    "Общее число мест должно быть от 1 до " + MAX_SEATS
                            + ", получено: " + totalSeats);
        }
        if (soldSeats < 0) {
            throw new IllegalArgumentException(
                    "Число проданных мест не может быть отрицательным: " + soldSeats);
        }
        if (soldSeats > totalSeats) {
            throw new IllegalArgumentException(
                    "Продано мест (" + soldSeats + ") больше, чем всего мест ("
                            + totalSeats + ")");
        }

        if (baggagePolicy == null) {
            throw new IllegalArgumentException("Правило багажа не задано");
        }

        this.number = number.trim();
        this.route = route;
        this.baggagePolicy = baggagePolicy;
        this.departureDate = departureDate;
        this.pricingStrategy = Objects.requireNonNull(pricingStrategy, "Стратегия ценообразования не задана");

        // Места создаются вместе с рейсом; первые soldSeats из них уже заняты
        this.seats = new Seat[totalSeats];
        for (int i = 0; i < totalSeats; i++) {
            seats[i] = new Seat(i + 1);
            if (i < soldSeats) {
                seats[i].occupy();
            }
        }

        // Счётчик увеличиваем В САМОМ КОНЦЕ: если любая проверка выше
        // бросила исключение, объект не создан и считаться не должен.
        flightsCount++;
    }

    public Flight(String number, Route route, int totalSeats) {
        this(number, route, totalSeats, 0);
    }

    // ---------- Геттеры (только то, что нужно читать снаружи) ----------

    public String getNumber() {
        return number;
    }

    /** Безопасно: Route неизменяем, испортить его через ссылку нельзя. */
    public Route getRoute() {
        return route;
    }

    /** Дата вылета или null, если она не назначена. */
    public LocalDate getDepartureDate() {
        return departureDate;
    }

    public int getTotalSeats() {
        return seats.length;
    }

    public synchronized int getSoldSeats() {
        int sold = 0;
        for (Seat seat : seats) {
            if (seat.isOccupied()) {
                sold++;
            }
        }
        return sold;
    }

    // ---------- Методы предметной области (вместо сеттеров) ----------

    public int getFreeSeats() {
        return getTotalSeats() - getSoldSeats();
    }

    public boolean isFull() {
        return getFreeSeats() == 0;
    }

    public double getLoadPercent() {
        return (double) getSoldSeats() * 100 / getTotalSeats();
    }

    public synchronized void setPricingStrategy(TicketPricingStrategy pricingStrategy) {
        this.pricingStrategy = Objects.requireNonNull(pricingStrategy, "Стратегия ценообразования не задана");
    }

    public synchronized double priceForFare(double farePrice) {
        return pricingStrategy.price(farePrice, getLoadPercent());
    }

    public synchronized FlightStatus status() {
        return state.status();
    }

    public synchronized boolean canSellTickets() {
        return state.canSellTickets();
    }

    public Subscription subscribeToStatus(Consumer<? super FlightStatusChanged> listener) {
        return statusChanges.subscribe(listener);
    }

    public synchronized void openCheckIn() {
        changeState(state.openCheckIn());
    }

    public synchronized void startBoarding() {
        changeState(state.startBoarding());
    }

    public synchronized void depart() {
        changeState(state.depart());
    }

    public synchronized void arrive() {
        changeState(state.arrive());
    }

    public synchronized void cancel() {
        changeState(state.cancel());
    }

    private void changeState(FlightState next) {
        FlightStatus previous = state.status();
        state = next;
        statusChanges.publish(new FlightStatusChanged(number, route, previous, next.status()));
    }

    public void sellTicket() {
        sellTicket(1);
    }

    public synchronized void sellTicket(int count) {
        state.requireSalesOpen();
        if (count <= 0) {
            throw new IllegalArgumentException(
                    "Количество билетов должно быть больше нуля, получено: " + count);
        }
        if (count > getFreeSeats()) {
            throw new IllegalStateException(
                    "Недостаточно свободных мест на рейсе " + number
                            + ": запрошено " + count + ", свободно " + getFreeSeats());
        }
        // занимаем первые свободные места
        int left = count;
        for (Seat seat : seats) {
            if (left == 0) {
                break;
            }
            if (!seat.isOccupied()) {
                seat.occupy();
                left--;
            }
        }
    }

    /** Номера свободных мест по возрастанию. Возвращается копия, места наружу не отдаются. */
    public synchronized List<Integer> getFreeSeatNumbers() {
        List<Integer> free = new ArrayList<>();
        for (Seat seat : seats) {
            if (!seat.isOccupied()) {
                free.add(seat.getNumber());
            }
        }
        return free;
    }

    /** Занять конкретное место. Нет такого места или оно занято - отказ. */
    public synchronized void occupySeat(int seatNumber) {
        state.requireSalesOpen();
        if (seatNumber < 1 || seatNumber > seats.length) {
            throw new IllegalArgumentException(
                    "Нет места с номером " + seatNumber + " на рейсе " + number);
        }
        Seat seat = seats[seatNumber - 1];
        if (seat.isOccupied()) {
            throw new IllegalStateException(
                    "Место " + seatNumber + " на рейсе " + number + " уже занято");
        }
        seat.occupy();
    }

    /** Удерживает место на время оформления билета и освобождает его при ошибке. */
    public synchronized <T> T withSeatReservation(int seatNumber, Supplier<T> issueTicket) {
        Objects.requireNonNull(issueTicket);
        occupySeat(seatNumber);
        boolean issued = false;
        try {
            T ticket = issueTicket.get();
            issued = true;
            return ticket;
        } finally {
            if (!issued) {
                seats[seatNumber - 1].release();
            }
        }
    }

    /** Доплата за багаж считается по правилу, которое рейсу передали при создании. */
    public double getBaggageSurcharge(double weightKg) {
        if (weightKg < 0) {
            throw new IllegalArgumentException("Вес багажа не может быть отрицательным: " + weightKg);
        }
        return baggagePolicy.surcharge(weightKg);
    }

    /** Статический метод вызывается через класс: Flight.getFlightsCount(). */
    public static int getFlightsCount() {
        return flightsCount;
    }

    @Override
    public String toString() {
        return String.format("Рейс %s [%s]: продано %d из %d (%.1f%%)",
                number, route, getSoldSeats(), getTotalSeats(), getLoadPercent());
    }
}
