package lab.airline.flight.lifecycle;

final class ArrivedFlightState implements FlightState {
    @Override
    public FlightStatus status() {
        return FlightStatus.ARRIVED;
    }
}
