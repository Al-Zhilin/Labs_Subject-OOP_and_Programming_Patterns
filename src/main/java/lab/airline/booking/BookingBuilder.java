package lab.airline.booking;

import lab.airline.flight.Flight;

/**
 * Строитель бронирования. Обязательные поля: рейс, пассажир, место.
 * Необязательные: багаж (по умолчанию 0 кг), питание (по умолчанию без питания), страховка (по умолчанию нет).
 * Методы задания значений только запоминают их; все проверки выполняет build().
 */
public class BookingBuilder {

    private Flight flight;
    private String passenger;
    private Integer seatNumber;       // null - место не выбрано
    private double baggageKg = 0;
    private MealType meal = MealType.NONE;
    private boolean insured = false;

    public BookingBuilder flight(Flight flight) {
        this.flight = flight;
        return this;
    }

    public BookingBuilder passenger(String passenger) {
        this.passenger = passenger;
        return this;
    }

    public BookingBuilder seat(int seatNumber) {
        this.seatNumber = seatNumber;
        return this;
    }

    public BookingBuilder baggageKg(double baggageKg) {
        this.baggageKg = baggageKg;
        return this;
    }

    public BookingBuilder meal(MealType meal) {
        this.meal = meal;
        return this;
    }

    public BookingBuilder insured(boolean insured) {
        this.insured = insured;
        return this;
    }

    /** Собрать бронирование. Нет обязательного поля или нарушен инвариант - исключение, объект не создаётся. */
    public Booking build() {
        if (flight == null) {
            throw new IllegalStateException("Не задан рейс");
        }
        if (passenger == null || passenger.isBlank()) {
            throw new IllegalStateException("Не задан пассажир");
        }
        if (seatNumber == null) {
            throw new IllegalStateException("Не выбрано место: бронирование без места не создаётся");
        }
        if (seatNumber < 1 || seatNumber > flight.getTotalSeats()) {
            throw new IllegalArgumentException("На рейсе " + flight.getNumber() + " нет места "
                    + seatNumber + " (мест: " + flight.getTotalSeats() + ")");
        }
        if (!flight.getFreeSeatNumbers().contains(seatNumber)) {
            throw new IllegalStateException("Место " + seatNumber + " на рейсе "
                    + flight.getNumber() + " уже занято");
        }
        if (!Double.isFinite(baggageKg) || baggageKg < 0) {
            throw new IllegalArgumentException("Вес багажа должен быть конечным и неотрицательным: " + baggageKg);
        }
        if (meal == null) {
            throw new IllegalArgumentException("Тип питания не задан");
        }
        return new Booking(flight, passenger.trim(), seatNumber, baggageKg, meal, insured);
    }
}
