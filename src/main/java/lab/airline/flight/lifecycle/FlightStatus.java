package lab.airline.flight.lifecycle;

/** Названия состояний для вывода. Переходы выполняют реализации FlightState. */
public enum FlightStatus {
    SCHEDULED, CHECK_IN, BOARDING, DEPARTED, ARRIVED, CANCELLED
}
