package lab.airline.flight.cabin;

import java.util.List;
import java.util.Objects;

/** Неизменяемая схема салона конкретного рейса, сгруппированная по рядам. */
public record CabinLayout(String flightNumber, List<List<String>> rows) {

    public CabinLayout {
        Objects.requireNonNull(flightNumber);
        rows = rows.stream().map(List::copyOf).toList();
    }
}
