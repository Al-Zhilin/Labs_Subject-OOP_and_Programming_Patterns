package lab.airline.booking.boarding.format;

import lab.airline.booking.Booking;

import java.util.Objects;

public record BoardingPassData(Booking booking, String gate, String passportNumber) {
    public BoardingPassData {
        Objects.requireNonNull(booking);
        if (gate == null || gate.isBlank()) {
            throw new IllegalArgumentException("Выход на посадку не указан");
        }
        gate = gate.trim();
        passportNumber = passportNumber == null ? "" : passportNumber.trim();
    }

    public BoardingPassData(Booking booking, String gate) {
        this(booking, gate, "");
    }
}
