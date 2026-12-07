package lab.airline.presentation.booking;

import lab.airline.booking.checkout.BookingResult;

import java.util.function.Supplier;

public final class PaymentButton {
    private final Supplier<BookingResult> pay;
    private boolean enabled;

    PaymentButton(Supplier<BookingResult> pay) {
        this.pay = pay;
    }

    public boolean isEnabled() {
        return enabled;
    }

    void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public BookingResult press() {
        if (!enabled) {
            return new BookingResult.Rejected("Проверьте рейс, пассажира, место и багаж");
        }
        return pay.get();
    }
}
