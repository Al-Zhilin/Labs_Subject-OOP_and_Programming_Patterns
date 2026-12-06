package lab.airline.schedule;

import lab.airline.flight.Flight;

import java.util.List;
import java.util.Optional;

/** Рабочее хранилище: расписание в памяти на основе класса Schedule. */
public class SchedulePersistence implements ScheduleRepository {

    private final Schedule schedule;

    public SchedulePersistence(Schedule schedule) {
        if (schedule == null) {
            throw new IllegalArgumentException("Расписание не задано");
        }
        this.schedule = schedule;
    }

    @Override
    public void save(Flight flight) {
        schedule.addFlight(flight);
    }

    @Override
    public Optional<Flight> findByNumber(String number) {
        return Optional.ofNullable(schedule.findByNumber(number));
    }

    @Override
    public List<Flight> findAll() {
        return List.of(schedule.getFlights());
    }
}
