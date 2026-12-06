package lab.airline.booking;

import lab.airline.flight.Flight;
import lab.airline.schedule.ScheduleRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Фейк: рабочее, но упрощённое хранилище - обычный список в памяти. */
class InMemoryScheduleRepository implements ScheduleRepository {

    private final List<Flight> flights = new ArrayList<>();

    @Override
    public void save(Flight flight) {
        flights.add(flight);
    }

    @Override
    public Optional<Flight> findByNumber(String number) {
        return flights.stream().filter(f -> f.getNumber().equals(number)).findFirst();
    }

    @Override
    public List<Flight> findAll() {
        return List.copyOf(flights);
    }
}
