package monitor.metrics;

import java.util.ArrayList;
import java.util.List;

/** Общий журнал, которым пользуются все датчики и поток сводки. */
public final class MetricJournal {

    private final List<Metric> metrics = new ArrayList<>();

    public synchronized void add(Metric metric) {
        metrics.add(metric);
    }

    public synchronized List<Metric> snapshot() {
        // Анализ будет работать с копией, пока датчики добавляют новые записи.
        return List.copyOf(metrics);
    }
}
