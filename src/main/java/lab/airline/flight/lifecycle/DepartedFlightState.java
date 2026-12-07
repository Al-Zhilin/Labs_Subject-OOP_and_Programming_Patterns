package lab.airline.flight.lifecycle;

final class DepartedFlightState implements FlightState {
    @Override
    public FlightStatus status() {
        return FlightStatus.DEPARTED;
    }

    @Override
    public FlightState arrive() {
        return new ArrivedFlightState();
    }
}
