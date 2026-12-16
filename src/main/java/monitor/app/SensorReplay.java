package monitor.app;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import monitor.metrics.Metric;
import monitor.metrics.MetricJournal;

final class SensorReplay {

    private static final Logger LOG = Logger.getLogger(SensorReplay.class.getName());
    private static final int SENSOR_COUNT = 3;

    private SensorReplay() {}

    static List<Metric> run(
            List<Metric> input,
            int periodSeconds,
            int delayMillis,
            Consumer<List<Metric>> printSummary)
            throws InterruptedException, ExecutionException {
        MetricJournal journal = new MetricJournal();

        // У каждого датчика свои строки, но журнал у всех один.
        List<Callable<Void>> tasks = new ArrayList<>();
        for (int sensor = 0; sensor < SENSOR_COUNT; sensor++) {
            int firstRow = sensor;
            tasks.add(
                    () -> {
                        for (int row = firstRow; row < input.size(); row += SENSOR_COUNT) {
                            Thread.sleep(delayMillis);
                            journal.add(input.get(row));
                        }
                        return null;
                    });
        }

        try (ExecutorService sensors =
                        Executors.newFixedThreadPool(
                                SENSOR_COUNT, Thread.ofPlatform().name("sensor-", 1).factory());
                ScheduledExecutorService background =
                        Executors.newSingleThreadScheduledExecutor(
                                Thread.ofPlatform().name("summary").factory())) {
            ScheduledFuture<?> periodic =
                    background.scheduleAtFixedRate(
                            () -> showSummary(journal, printSummary),
                            periodSeconds,
                            periodSeconds,
                            TimeUnit.SECONDS);
            try {
                for (Future<Void> task : sensors.invokeAll(tasks)) {
                    task.get(); // Здесь главный поток замечает сбой датчика.
                }
            } finally {
                periodic.cancel(false);
            }
        }
        return journal.snapshot();
    }

    private static void showSummary(MetricJournal journal, Consumer<List<Metric>> printSummary) {
        try {
            printSummary.accept(journal.snapshot());
        } catch (RuntimeException error) {
            LOG.log(Level.SEVERE, "Сбой фоновой сводки", error);
        }
    }
}
