package lab.airline.flight.lifecycle;

final class ScheduledFlightState implements FlightState {
    @Override
    public FlightStatus status() {
        return FlightStatus.SCHEDULED;
    }

    @Override
    public FlightState openCheckIn() {
        return new CheckInFlightState();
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
