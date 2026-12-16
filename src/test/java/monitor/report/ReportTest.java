package monitor.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import monitor.metrics.Metric;
import org.junit.jupiter.api.Test;

class ReportTest {

    private static final LocalDateTime FROM = LocalDateTime.parse("2026-12-15T10:00");
    private static final LocalDateTime TO = FROM.plusHours(1);

    @Test
    void groupsByServerAndCalculatesInsideInclusivePeriod() {
        List<Metric> input =
                List.of(
                        new Metric("b", FROM, 20, 40),
                        new Metric("b", TO, 80, 60),
                        new Metric("b", TO.plusSeconds(1), 100, 100),
                        new Metric("a", FROM.minusSeconds(1), 100, 100),
                        new Metric("a", FROM.plusMinutes(1), 10, 90));
        assertEquals(
                List.of(
                        new ServerStats("a", 1, 10, 10, 90, 90),
                        new ServerStats("b", 2, 50, 80, 50, 60)),
                Report.summarize(input, FROM, TO));
    }

    @Test
    void flagsEitherResourceAndThresholdEqualityIsAllowed() {
        ServerStats cpu = new ServerStats("cpu", 1, 81, 81, 85, 85);
        ServerStats ram = new ServerStats("ram", 1, 80, 80, 86, 86);
        ServerStats equal = new ServerStats("equal", 1, 80, 80, 85, 85);
        assertTrue(cpu.exceeds(80, 85));
        assertTrue(ram.exceeds(80, 85));
        assertFalse(equal.exceeds(80, 85));
    }

    @Test
    void emptyPeriodDoesNotProduceServerRows() {
        assertEquals(
                List.of(),
                Report.summarize(List.of(new Metric("a", TO.plusHours(1), 1, 1)), FROM, TO));
        String result = Report.format(List.of(), FROM, TO, 80, 85);
        assertTrue(result.contains("Замеров в периоде: 0"));
        assertTrue(result.endsWith(": нет\n"));
    }
}
