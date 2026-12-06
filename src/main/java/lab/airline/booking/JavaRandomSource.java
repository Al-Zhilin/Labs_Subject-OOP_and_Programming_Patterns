package lab.airline.booking;

import java.util.Random;

public class JavaRandomSource implements RandomSource {

    private final Random random = new Random();

    @Override
    public int nextInt(int bound) {
        return random.nextInt(bound);
    }
}
