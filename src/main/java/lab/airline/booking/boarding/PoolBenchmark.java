package lab.airline.booking.boarding;

import java.util.Arrays;

/**
 * Измерение: время печати 1000 посадочных талонов.
 * Команда запуска — {@code java -cp target/classes lab.airline.booking.boarding.PoolBenchmark}.
 * Каждый вариант прогревается, затем измеряется RUNS раз. В отчёт идут медиана и минимум.
 * Это точка сборки измерения, поэтому здесь создаются конкретные классы.
 */
public class PoolBenchmark {

    private static final int TICKETS = 1000;
    private static final int WARMUP_RUNS = 10;
    private static final int RUNS = 30;

    /** Без пула: на каждый талон создаётся новый объект. */
    private static long printWithoutPool() {
        long printedBytes = 0;
        for (int i = 0; i < TICKETS; i++) {
            BoardingPass pass = new BoardingPass();
            pass.fill("Пассажир " + i, "SU-" + (i % 50 + 1), i % 200 + 1);
            printedBytes += pass.print();
        }
        return printedBytes;
    }

    /** С пулом: талоны берутся из пула и возвращаются в него после печати. */
    private static long printWithPool(BoardingPassPool pool) {
        long printedBytes = 0;
        for (int i = 0; i < TICKETS; i++) {
            BoardingPass pass = pool.acquire();
            pass.fill("Пассажир " + i, "SU-" + (i % 50 + 1), i % 200 + 1);
            printedBytes += pass.print();
            pool.release(pass);
        }
        return printedBytes;
    }

    private static long[] measure(java.util.function.LongSupplier task) {
        long checksum = 0;
        for (int i = 0; i < WARMUP_RUNS; i++) {
            checksum += task.getAsLong();
        }
        long[] nanos = new long[RUNS];
        for (int i = 0; i < RUNS; i++) {
            long start = System.nanoTime();
            checksum += task.getAsLong();
            nanos[i] = System.nanoTime() - start;
        }
        if (checksum == 0) {
            System.out.println("нет данных");   // не даёт оптимизатору выбросить печать
        }
        Arrays.sort(nanos);
        return nanos;
    }

    private static void report(String title, long[] sortedNanos) {
        double median = sortedNanos[sortedNanos.length / 2] / 1_000_000.0;
        double min = sortedNanos[0] / 1_000_000.0;
        System.out.printf("%-12s медиана %8.3f мс, минимум %8.3f мс (на %d талонов, %d замеров)%n",
                title, median, min, TICKETS, RUNS);
    }

    public static void main(String[] args) {
        report("Без пула:", measure(PoolBenchmark::printWithoutPool));
        BoardingPassPool pool = new BoardingPassPool(8);
        report("С пулом:", measure(() -> printWithPool(pool)));
    }
}
