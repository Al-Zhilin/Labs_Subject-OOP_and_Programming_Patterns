package lab.airline.flight.lifecycle;

final class CheckInFlightState implements FlightState {
    @Override
    public FlightStatus status() {
        return FlightStatus.CHECK_IN;
    }

    @Override
    public FlightState startBoarding() {
        return new BoardingFlightState();
    }

    @Override
    public FlightState cancel() {
        return new CancelledFlightState();
    }

    @Override
    public void requireSalesOpen() {
        // Продажи открыты.
    }
}
