package lab.airline.booking;

import lab.airline.flight.Flight;

/**
 * Бронирование: рейс, пассажир, место, багаж, питание, страховка.
 * Неизменяемый: все поля final, сеттеров нет. Создаётся только строителем BookingBuilder,
 * который проверяет обязательные поля и инварианты.
 */
public final class Booking {

    private final Flight flight;
    private final String passenger;
    private final int seatNumber;
    private final double baggageKg;
    private final MealType meal;
    private final boolean insured;

    // package-private: создать бронирование в обход строителя нельзя
    Booking(Flight flight, String passenger, int seatNumber,
            double baggageKg, MealType meal, boolean insured) {
        this.flight = flight;
        this.passenger = passenger;
        this.seatNumber = seatNumber;
        this.baggageKg = baggageKg;
        this.meal = meal;
        this.insured = insured;
    }

    public Flight getFlight() {
        return flight;
    }

    public String getPassenger() {
        return passenger;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public double getBaggageKg() {
        return baggageKg;
    }

    public MealType getMeal() {
        return meal;
    }

    public boolean isInsured() {
        return insured;
    }

    @Override
    public String toString() {
        return String.format("Бронь %s: %s, место %d, багаж %.1f кг, питание %s, страховка %s",
                flight.getNumber(), passenger, seatNumber, baggageKg, meal, insured ? "да" : "нет");
    }
}
