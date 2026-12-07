package lab.airline.booking.payment;

/** При отказе бросает исключение и оставляет баланс без списания. */
public interface PaymentGateway {

    void charge(double amount);
}
