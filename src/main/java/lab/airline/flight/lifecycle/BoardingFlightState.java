package lab.airline.flight.lifecycle;

final class BoardingFlightState implements FlightState {
    @Override
    public FlightStatus status() {
        return FlightStatus.BOARDING;
    }

    @Override
    public FlightState depart() {
        return new DepartedFlightState();
    }

    @Override
    public FlightState cancel() {
        return new CancelledFlightState();
    }
}
