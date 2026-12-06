package lab.airline.booking;

/** Источник случайных чисел. */
public interface RandomSource {

    /** Число от 0 (включительно) до bound (не включая). */
    int nextInt(int bound);
}
