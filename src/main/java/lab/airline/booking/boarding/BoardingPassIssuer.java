package lab.airline.booking.boarding;

import lab.airline.booking.Booking;

import java.util.Objects;

/** Формирует текст талона в памяти и возвращает буфер в пул. */
public class BoardingPassIssuer {

    private final BoardingPassPool pool;

    public BoardingPassIssuer(BoardingPassPool pool) {
        this.pool = Objects.requireNonNull(pool);
    }

    public String prepare(Booking booking) {
        BoardingPass pass = pool.acquire();
        try {
            pass.fill(booking.getPassenger(), booking.getFlight().getNumber(), booking.getSeatNumber());
            pass.print();
            return pass.printedText();
        } finally {
            pool.release(pass);
        }
    }
}
