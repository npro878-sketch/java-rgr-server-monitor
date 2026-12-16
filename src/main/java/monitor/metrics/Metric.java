package monitor.metrics;

import java.time.LocalDateTime;

/** Один замер нагрузки. После создания поля не меняются. */
public record Metric(String server, LocalDateTime timestamp, double cpu, double ram) {

    public Metric {
        if (server.isBlank()) {
            throw new IllegalArgumentException("Пустое имя сервера");
        }
        checkPercent(cpu, "CPU");
        checkPercent(ram, "RAM");
    }

    public static void checkPercent(double value, String field) {
        if (!Double.isFinite(value) || value < 0 || value > 100) {
            throw new IllegalArgumentException(field + " должен быть числом от 0 до 100");
        }
    }
}
