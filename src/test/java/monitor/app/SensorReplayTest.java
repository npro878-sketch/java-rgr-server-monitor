package monitor.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import monitor.metrics.Metric;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class SensorReplayTest {

    @Test
    @Timeout(8)
    void putsAllMetricsIntoJournalAndPrintsPeriodicSummary() throws Exception {
        List<Metric> input = new ArrayList<>();
        LocalDateTime time = LocalDateTime.parse("2026-12-15T10:00");
        for (int i = 0; i < 21; i++) {
            input.add(new Metric("srv", time.plusSeconds(i), 30, 40));
        }
        List<Integer> snapshots = new ArrayList<>();
        List<Metric> result =
                SensorReplay.run(input, 1, 230, snapshot -> snapshots.add(snapshot.size()));

        assertEquals(input.size(), result.size());
        assertEquals(new HashSet<>(input), new HashSet<>(result));
        assertFalse(snapshots.isEmpty());
    }
}
