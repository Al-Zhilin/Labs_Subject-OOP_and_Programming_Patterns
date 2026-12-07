package lab.airline.flight.cabin;

import java.util.Objects;

public class LazyCabinLayout implements CabinLayoutSource {

    private final CabinLayoutSource source;
    private CabinLayout layout;

    public LazyCabinLayout(CabinLayoutSource source) {
        this.source = Objects.requireNonNull(source);
    }

    @Override
    public synchronized CabinLayout load() {
        if (layout == null) {
            layout = Objects.requireNonNull(source.load(), "Источник вернул пустую схему салона");
        }
        return layout;
    }
}
