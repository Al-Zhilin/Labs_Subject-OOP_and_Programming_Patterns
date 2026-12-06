package lab.airline.booking;

import lab.airline.flight.Flight;
import lab.airline.schedule.ScheduleRepository;

import java.util.List;
import java.time.temporal.ChronoUnit;

/**
 * Бронирование: сбор за позднее бронирование (зависит от даты),
 * случайное распределение мест (зависит от случайности), расписание (зависит от хранилища).
 * Все три источника передаются снаружи, поэтому в тестах их можно подменить.
 */
public class BookingService {

    /** Бронирование считается поздним, если до вылета меньше этого числа дней. */
    public static final int LATE_BOOKING_DAYS = 3;

    /** Сбор за позднее бронирование, процент от цены билета. */
    public static final double LATE_FEE_PERCENT = 10;

    private final TimeSource time;
    private final RandomSource random;
    private final ScheduleRepository repository;

    public BookingService(TimeSource time, RandomSource random, ScheduleRepository repository) {
        if (time == null || random == null || repository == null) {
            throw new IllegalArgumentException("Источник времени, случайности и хранилище должны быть заданы");
        }
        this.time = time;
        this.random = random;
        this.repository = repository;
    }

    /** Сбор за позднее бронирование: LATE_FEE_PERCENT от цены, если до вылета меньше LATE_BOOKING_DAYS дней. */
    public double lateBookingFee(Flight flight, double ticketPrice) {
        if (flight == null) {
            throw new IllegalArgumentException("Рейс не задан");
        }
        if (ticketPrice < 0) {
            throw new IllegalArgumentException("Цена билета не может быть отрицательной: " + ticketPrice);
        }
        if (flight.getDepartureDate() == null) {
            throw new IllegalStateException("У рейса " + flight.getNumber() + " не назначена дата вылета");
        }
        long daysBefore = ChronoUnit.DAYS.between(time.today(), flight.getDepartureDate());
        if (daysBefore < 0) {
            throw new IllegalStateException("Рейс " + flight.getNumber() + " уже вылетел");
        }
        if (daysBefore < LATE_BOOKING_DAYS) {
            return ticketPrice * LATE_FEE_PERCENT / 100;
        }
        return 0;
    }

    /** Занять случайное свободное место и вернуть его номер. */
    public int assignRandomSeat(Flight flight) {
        if (flight == null) {
            throw new IllegalArgumentException("Рейс не задан");
        }
        List<Integer> free = flight.getFreeSeatNumbers();
        if (free.isEmpty()) {
            throw new IllegalStateException("На рейсе " + flight.getNumber() + " нет свободных мест");
        }
        int seatNumber = free.get(random.nextInt(free.size()));
        flight.occupySeat(seatNumber);
        return seatNumber;
    }

    /** Добавить рейс в расписание. Рейс с таким номером уже есть - отказ. */
    public void addToSchedule(Flight flight) {
        if (flight == null) {
            throw new IllegalArgumentException("Рейс не задан");
        }
        if (repository.findByNumber(flight.getNumber()).isPresent()) {
            throw new IllegalArgumentException("Рейс " + flight.getNumber() + " уже есть в расписании");
        }
        repository.save(flight);
    }

    /** Продать билеты на рейс из расписания. Рейса нет - отказ. */
    public void sellTickets(String number, int count) {
        Flight flight = repository.findByNumber(number).orElseThrow(
                () -> new IllegalArgumentException("Рейса " + number + " нет в расписании"));
        flight.sellTicket(count);
    }
}
