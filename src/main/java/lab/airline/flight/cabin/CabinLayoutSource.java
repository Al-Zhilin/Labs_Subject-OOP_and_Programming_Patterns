package lab.airline.flight.cabin;

/** Загружает схему одного рейса, выбранного при создании источника. */
@FunctionalInterface
public interface CabinLayoutSource {

    CabinLayout load();
}
