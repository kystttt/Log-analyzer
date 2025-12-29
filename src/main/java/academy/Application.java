package academy;

import academy.core.NginxLogParser;
import academy.input.FileLogOpener;
import academy.input.WebLogOpener;
import academy.utils.DateRange;
import academy.utils.LogAnalyzerRunner;
import academy.utils.LogPathResolver;
import academy.utils.OutputFormatterFactory;
import academy.utils.ReportFormat;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Callable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "log-analyzer", mixinStandardHelpOptions = true, description = "Анализирует Nginx логи")
public class Application implements Callable<Integer> {

    private static final Logger log = LogManager.getLogger(Application.class);

    @Option(
            names = {"--path", "-p"},
            required = true,
            description = "Путь(и) к логам: локальные файлы, glob-ы или URL",
            arity = "1..*")
    private String[] paths;

    @Option(
            names = {"--format", "-f"},
            required = true,
            description = "Формат отчёта: json, markdown, adoc")
    private String format;

    @Option(
            names = {"--output", "-o"},
            required = true,
            description = "Путь для файла статистики")
    private String outputPath;

    @Option(
            names = {"--from"},
            description = "Начальная дата в ISO8601 (yyyy-MM-dd)")
    private String from;

    @Option(
            names = {"--to"},
            description = "Конечная дата в ISO8601 (yyyy-MM-dd)")
    private String to;

    @Override
    public Integer call() {
        try {
            LocalDate fromDate = (from == null || from.isBlank()) ? null : LocalDate.parse(from);
            LocalDate toDate = (to == null || to.isBlank()) ? null : LocalDate.parse(to);

            AppConfig cfg = new AppConfig(
                    List.of(paths), ReportFormat.parse(format), Path.of(outputPath), DateRange.of(fromDate, toDate));

            LogAnalyzerRunner runner = new LogAnalyzerRunner(
                    new LogPathResolver(),
                    new FileLogOpener(),
                    new WebLogOpener(),
                    new NginxLogParser(),
                    new OutputFormatterFactory());

            runner.run(cfg);
            return 0;

        } catch (java.time.format.DateTimeParseException e) {
            System.err.println("Bad date, expected ISO8601 yyyy-MM-dd: " + e.getParsedString());
            return 2;
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            log.error("Usage error", e);
            return 2;
        } catch (Exception e) {
            log.error("Unexpected error", e);
            System.err.println("Unexpected error: " + e.getMessage());
            return 1;
        }
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Application()).execute(args);
        System.exit(exitCode);
    }
}
