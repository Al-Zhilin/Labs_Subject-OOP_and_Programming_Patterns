package lab.airline.booking;

/** Заглушка: «случайное» число всегда задано заранее. */
class FixedRandomSource implements RandomSource {

    private final int value;

    FixedRandomSource(int value) {
        this.value = value;
    }

    @Override
    public int nextInt(int bound) {
        return value;
    }
}
