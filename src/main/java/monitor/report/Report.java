package monitor.report;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import monitor.metrics.Metric;

public final class Report {

    private Report() {}

    public static List<ServerStats> summarize(
            List<Metric> metrics, LocalDateTime from, LocalDateTime to) {
        Map<String, List<Metric>> byServer = new TreeMap<>();
        for (Metric metric : metrics) {
            // Записи ровно на границах тоже входят в период.
            if (metric.timestamp().isBefore(from) || metric.timestamp().isAfter(to)) {
                continue;
            }
            byServer.computeIfAbsent(metric.server(), server -> new ArrayList<>()).add(metric);
        }

        List<ServerStats> result = new ArrayList<>();
        byServer.forEach((server, rows) -> result.add(ServerStats.calculate(server, rows)));
        return result;
    }

    public static String format(
            List<Metric> metrics,
            LocalDateTime from,
            LocalDateTime to,
            double cpuLimit,
            double ramLimit) {
        List<ServerStats> stats = summarize(metrics, from, to);
        int rows = 0;
        for (ServerStats item : stats) {
            rows += item.count();
        }
        StringBuilder text = new StringBuilder();
        text.append("Период: ").append(periodLabel(from, to)).append('\n');
        text.append("Замеров в периоде: ").append(rows).append('\n');

        List<String> alerts = new ArrayList<>();
        for (ServerStats item : stats) {
            text.append(
                    String.format(
                            Locale.ROOT,
                            "%s | замеров: %d | CPU сред./макс.: %.2f%% / %.2f%%"
                                    + " | RAM сред./макс.: %.2f%% / %.2f%%\n",
                            item.server(),
                            item.count(),
                            item.avgCpu(),
                            item.maxCpu(),
                            item.avgRam(),
                            item.maxRam()));
            if (item.exceeds(cpuLimit, ramLimit)) {
                alerts.add(item.server());
            }
        }

        text.append(
                String.format(
                        Locale.ROOT, "Серверы с CPU > %s%% или RAM > %s%%: ", cpuLimit, ramLimit));
        text.append(alerts.isEmpty() ? "нет" : String.join(", ", alerts)).append('\n');
        return text.toString();
    }

    private static String periodLabel(LocalDateTime from, LocalDateTime to) {
        if (from.equals(LocalDateTime.MIN) && to.equals(LocalDateTime.MAX)) {
            return "весь файл";
        }
        return "с " + from + " по " + to + " включительно";
    }
}
