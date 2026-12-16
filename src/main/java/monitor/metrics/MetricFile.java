package monitor.metrics;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public final class MetricFile {

    private static final Logger LOG = Logger.getLogger(MetricFile.class.getName());
    private static final String HEADER = "server,timestamp,cpu,ram";

    private MetricFile() {
    }

    public static List<Metric> read(Path path) throws IOException {
        List<Metric> metrics = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 && line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }
                if (line.isBlank() || (lineNumber == 1 && line.strip().equals(HEADER))) {
                    continue;
                }
                // Ошибка в одной строке не мешает прочитать следующие.
                try {
                    metrics.add(parse(line));
                } catch (IllegalArgumentException | DateTimeParseException error) {
                    LOG.warning("Строка " + lineNumber + " пропущена: " + error.getMessage());
                }
            }
        }
        return metrics;
    }

    static Metric parse(String line) {
        String[] fields = line.split(",", -1);
        if (fields.length != 4) {
            throw new IllegalArgumentException("ожидалось 4 поля через запятую");
        }
        return new Metric(
                fields[0].strip(),
                LocalDateTime.parse(fields[1].strip()),
                Double.parseDouble(fields[2].strip()),
                Double.parseDouble(fields[3].strip()));
    }
}
