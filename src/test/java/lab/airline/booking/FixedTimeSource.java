package lab.airline.booking;

import java.time.LocalDate;

/** Заглушка: «сегодня» всегда одна и та же дата. */
class FixedTimeSource implements TimeSource {

    private final LocalDate today;

    FixedTimeSource(LocalDate today) {
        this.today = today;
    }

    @Override
    public LocalDate today() {
        return today;
    }
}
