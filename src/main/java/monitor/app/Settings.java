package monitor.app;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import monitor.metrics.Metric;
import monitor.report.Report;

record Settings(
        Path input,
        double cpuLimit,
        double ramLimit,
        int periodSeconds,
        LocalDateTime from,
        LocalDateTime to) {

    static Settings parse(String[] args) {
        int size = args.length;
        if (size != 0 && size != 1 && size != 3 && size != 4 && size != 6) {
            throw new IllegalArgumentException(
                    "Параметры: [файл [порогCPU порогRAM [K [начало конец]]]]");
        }

        Path input = Path.of(size == 0 ? "data/metrics.csv" : args[0]);
        double cpu = size >= 3 ? Double.parseDouble(args[1]) : 80;
        double ram = size >= 3 ? Double.parseDouble(args[2]) : 85;
        int seconds = size >= 4 ? Integer.parseInt(args[3]) : 1;
        LocalDateTime from = size == 6 ? LocalDateTime.parse(args[4]) : LocalDateTime.MIN;
        LocalDateTime to = size == 6 ? LocalDateTime.parse(args[5]) : LocalDateTime.MAX;

        Metric.checkPercent(cpu, "Порог CPU");
        Metric.checkPercent(ram, "Порог RAM");
        if (seconds <= 0) {
            throw new IllegalArgumentException("K должен быть целым числом секунд больше нуля");
        }
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("Начало периода позже конца");
        }
        return new Settings(input, cpu, ram, seconds, from, to);
    }

    String formatReport(List<Metric> metrics) {
        return Report.format(metrics, from, to, cpuLimit, ramLimit);
    }
}
