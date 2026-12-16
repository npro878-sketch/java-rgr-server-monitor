package monitor.metrics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MetricFileTest {

    @TempDir Path directory;

    @Test
    void readsUtf8AndPercentBoundaries() {
        Metric metric = MetricFile.parse("сервер-1,2026-12-15T10:00:00,0,100");
        assertEquals(
                new Metric("сервер-1", LocalDateTime.parse("2026-12-15T10:00"), 0, 100), metric);
    }

    @ParameterizedTest
    @ValueSource(strings = {"NaN", "Infinity", "101", "-1", "", "нет"})
    void rejectsInvalidPercent(String value) {
        assertThrows(
                IllegalArgumentException.class,
                () -> MetricFile.parse("srv,2026-12-15T10:00," + value + ",45"));
    }

    @Test
    void rejectsWrongDate() {
        assertThrows(
                DateTimeParseException.class, () -> MetricFile.parse("srv,2026-02-30T10:00,30,45"));
    }

    @Test
    void continuesAfterBadRows() throws Exception {
        Path input =
                Files.writeString(
                        directory.resolve("metrics.csv"),
                        """
                \uFEFFserver,timestamp,cpu,ram
                сервер-1,2026-12-15T10:00,25.5,42
                битая строка
                сервер-2,2026-12-15T10:00,12,
                сервер-2,2026-12-15T10:01,12,40
                """);
        List<Metric> metrics = MetricFile.read(input);
        assertEquals(2, metrics.size());
        assertEquals("сервер-1", metrics.getFirst().server());
        assertEquals("сервер-2", metrics.getLast().server());
    }

    @Test
    void snapshotDoesNotChangeAfterNewWrites() {
        MetricJournal journal = new MetricJournal();
        List<Metric> snapshot = journal.snapshot();
        Metric metric = MetricFile.parse("srv,2026-12-15T10:00,22,33");
        journal.add(metric);
        assertEquals(List.of(), snapshot);
        assertEquals(List.of(metric), journal.snapshot());
        assertThrows(UnsupportedOperationException.class, () -> journal.snapshot().add(metric));
    }
}
