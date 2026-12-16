package monitor.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class SettingsTest {

    @Test
    void defaultInputAndThresholdsAreReadyToUse() {
        Settings settings = Settings.parse(new String[0]);
        assertEquals(Path.of("data/metrics.csv"), settings.input());
        assertEquals(80, settings.cpuLimit());
        assertEquals(85, settings.ramLimit());
        assertEquals(1, settings.periodSeconds());
    }

    @Test
    void rejectsBadPeriodAndZeroInterval() {
        assertThrows(
                IllegalArgumentException.class,
                () -> Settings.parse(new String[] {"a.csv", "80", "85", "0"}));
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        Settings.parse(
                                new String[] {
                                    "a.csv", "80", "85", "1", "2026-12-15T11:00", "2026-12-15T10:00"
                                }));
    }
}
