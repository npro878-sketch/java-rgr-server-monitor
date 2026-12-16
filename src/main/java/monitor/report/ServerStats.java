package monitor.report;

import java.util.List;
import monitor.metrics.Metric;

public record ServerStats(String server, int count, double avgCpu, double maxCpu,
                          double avgRam, double maxRam) {

    static ServerStats calculate(String server, List<Metric> metrics) {
        double sumCpu = 0;
        double sumRam = 0;
        double maxCpu = 0;
        double maxRam = 0;

        for (Metric metric : metrics) {
            sumCpu += metric.cpu();
            sumRam += metric.ram();
            maxCpu = Math.max(maxCpu, metric.cpu());
            maxRam = Math.max(maxRam, metric.ram());
        }

        int count = metrics.size();
        return new ServerStats(server, count, sumCpu / count, maxCpu, sumRam / count, maxRam);
    }

    public boolean exceeds(double cpuLimit, double ramLimit) {
        return maxCpu > cpuLimit || maxRam > ramLimit;
    }
}
