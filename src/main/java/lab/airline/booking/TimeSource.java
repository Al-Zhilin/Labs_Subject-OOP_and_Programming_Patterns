package lab.airline.booking;

import java.time.LocalDate;

/** Источник текущей даты. Рабочий код не обращается к системным часам напрямую. */
public interface TimeSource {

    LocalDate today();
}
