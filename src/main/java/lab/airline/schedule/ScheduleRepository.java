package lab.airline.schedule;

import lab.airline.flight.Flight;

import java.util.List;
import java.util.Optional;

/** Хранилище расписания рейсов. */
public interface ScheduleRepository {

    void save(Flight flight);

    Optional<Flight> findByNumber(String number);

    List<Flight> findAll();
}
