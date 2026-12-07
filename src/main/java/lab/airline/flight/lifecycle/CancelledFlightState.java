package lab.airline.flight.lifecycle;

final class CancelledFlightState implements FlightState {
    @Override
    public FlightStatus status() {
        return FlightStatus.CANCELLED;
    }
}
