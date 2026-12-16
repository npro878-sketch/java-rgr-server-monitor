package monitor.app;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import monitor.metrics.Metric;
import monitor.metrics.MetricFile;

public final class Main {

    private static final Logger LOG = Logger.getLogger(Main.class.getName());
    private static final int REPLAY_DELAY_MILLIS = 250;

    private Main() {}

    public static void main(String[] args) {
        LOG.info("Мониторинг запущен");
        int status = run(args);
        LOG.info("Обработка завершена. Код: " + status);
        if (status != 0) {
            System.exit(status);
        }
    }

    private static int run(String[] args) {
        try {
            Settings settings = Settings.parse(args);
            Path output = Path.of("report.txt");
            if (Files.exists(output) && Files.isSameFile(settings.input(), output)) {
                throw new IllegalArgumentException("Входной файл совпадает с report.txt");
            }

            List<Metric> input = MetricFile.read(settings.input());
            LOG.info("Прочитано корректных замеров: " + input.size());

            List<Metric> journal =
                    SensorReplay.run(
                            input,
                            settings.periodSeconds(),
                            REPLAY_DELAY_MILLIS,
                            snapshot -> {
                                System.out.println("\nПромежуточная сводка");
                                System.out.print(settings.formatReport(snapshot));
                            });

            String report = settings.formatReport(journal);
            Files.writeString(output, report, StandardCharsets.UTF_8);
            System.out.println("\nИтоговый отчёт");
            System.out.print(report);
            LOG.info("Отчёт сохранён: " + output.toAbsolutePath());
            return 0;
        } catch (IllegalArgumentException | DateTimeParseException error) {
            LOG.severe("Неверные параметры: " + error.getMessage());
        } catch (IOException error) {
            LOG.severe("Ошибка работы с файлом: " + error.getMessage());
        } catch (ExecutionException error) {
            LOG.log(Level.SEVERE, "Сбой датчика", error.getCause());
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            LOG.log(Level.SEVERE, "Обработка прервана", error);
        }
        return 1;
    }
}
