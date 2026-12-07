package lab.airline.presentation;

import lab.airline.flight.lifecycle.FlightStatusChanged;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/** Табло обновляет строку рейса при уведомлении домена. */
public final class DepartureBoard implements Consumer<FlightStatusChanged> {
    private final Map<String, String> rows = new ConcurrentHashMap<>();
    private final Consumer<String> render;

    public DepartureBoard(Consumer<String> render) {
        this.render = Objects.requireNonNull(render);
    }

    @Override
    public void accept(FlightStatusChanged event) {
        String status = switch (event.current()) {
            case SCHEDULED -> "по расписанию";
            case CHECK_IN -> "регистрация";
            case BOARDING -> "посадка";
            case DEPARTED -> "вылетел";
            case ARRIVED -> "прибыл";
            case CANCELLED -> "отменён";
        };
        String row = event.flightNumber() + " | " + event.route() + " | " + status;
        rows.put(event.flightNumber(), row);
        render.accept(row);
    }

    public Map<String, String> rows() {
        return Map.copyOf(rows);
    }
}
