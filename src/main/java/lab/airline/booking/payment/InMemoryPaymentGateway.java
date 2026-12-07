package lab.airline.booking.payment;

import java.math.BigDecimal;

/** Учебная оплата с локального баланса. */
public class InMemoryPaymentGateway implements PaymentGateway {

    private BigDecimal balance;

    public InMemoryPaymentGateway(double balance) {
        this.balance = money(balance);
    }

    @Override
    public synchronized void charge(double amount) {
        BigDecimal debit = money(amount);
        if (balance.compareTo(debit) < 0) {
            throw new IllegalStateException("Оплата отклонена: недостаточно средств");
        }
        balance = balance.subtract(debit);
    }

    public synchronized double remainingBalance() {
        return balance.doubleValue();
    }

    private static BigDecimal money(double amount) {
        if (!Double.isFinite(amount) || amount < 0) {
            throw new IllegalArgumentException("Сумма должна быть конечной и неотрицательной");
        }
        return BigDecimal.valueOf(amount);
    }
}
