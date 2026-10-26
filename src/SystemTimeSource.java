import java.time.LocalDate;

public class SystemTimeSource implements TimeSource {

    @Override
    public LocalDate today() {
        return LocalDate.now();
    }
}
