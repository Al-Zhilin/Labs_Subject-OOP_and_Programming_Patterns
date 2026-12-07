package lab.airline.flight.lifecycle;

public sealed interface FlightState permits ScheduledFlightState, CheckInFlightState,
        BoardingFlightState, DepartedFlightState, ArrivedFlightState, CancelledFlightState {

    static FlightState scheduled() {
        return new ScheduledFlightState();
    }

    FlightStatus status();

    default FlightState openCheckIn() {
        throw forbidden("открыть регистрацию");
    }

    default FlightState startBoarding() {
        throw forbidden("начать посадку");
    }

    default FlightState depart() {
        throw forbidden("отметить вылет");
    }

    default FlightState arrive() {
        throw forbidden("отметить прибытие");
    }

    default FlightState cancel() {
        throw forbidden("отменить рейс");
    }

    default boolean canSellTickets() {
        return false;
    }

    default void requireSalesOpen() {
        if (!canSellTickets()) {
            throw forbidden("продать билет");
        }
    }

    private IllegalStateException forbidden(String action) {
        return new IllegalStateException("Действие «" + action + "» недоступно в состоянии " + status());
    }
}
