package academy;

import academy.core.LogParser;
import academy.core.LogReportMapper;
import academy.core.LogsStatsCollector;
import academy.core.NginxLogParser;
import academy.dto.LogReport;
import academy.input.FileLogOpener;
import academy.input.LogOpener;
import academy.input.WebLogOpener;
import academy.utils.LogPathResolver;
import academy.utils.OutputFormatterFactory;
import academy.utils.formater.OutputFormat;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "log-analyzer", mixinStandardHelpOptions = true, description = "Анализирует Nginx логи")
public class Application implements Runnable {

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
    public void run() {
        try {
            LocalDate fromDate = null;
            LocalDate toDate = null;

            if (from != null && !from.isBlank()) {
                try {
                    fromDate = LocalDate.parse(from);
                } catch (DateTimeParseException e) {
                    System.err.println("Bad --from date, expected ISO8601 yyyy-MM-dd: " + from);
                    System.exit(2);
                }
            }
            if (to != null && !to.isBlank()) {
                try {
                    toDate = LocalDate.parse(to);
                } catch (DateTimeParseException e) {
                    System.err.println("Bad --to date, expected ISO8601 yyyy-MM-dd: " + to);
                    System.exit(2);
                }
            }
            if (fromDate != null && toDate != null && !fromDate.isBefore(toDate) && !fromDate.equals(toDate)) {
                System.err.println("--from must be < --to (inclusive range)");
                System.exit(2);
            }

            LogParser parser = new NginxLogParser();
            LogsStatsCollector stats = new LogsStatsCollector();

            LogPathResolver resolver = new LogPathResolver();
            LogOpener fileOpener = new FileLogOpener();
            LogOpener webOpener = new WebLogOpener();
            OutputFormatterFactory factory = new OutputFormatterFactory();
            OutputFormat formatter = factory.get(format);

            List<String> reportFiles = new ArrayList<>();

            for (String p : paths) {
                if (resolver.isRemote(p)) {
                    ensureSupportedExtension(p);
                    log.info("Reading remote log: {}", p);
                    try (Stream<String> lines = webOpener.openLog(p)) {
                        stats.acceptAll(lines, parser, fromDate, toDate);
                    }
                    reportFiles.add(p);
                } else {
                    log.info("Resolving local pattern: {}", p);
                    List<Path> files = resolver.resolveLocal(p);
                    for (Path path : files) {
                        if (path == null) {
                            log.warn("Resolved path is null, skipping");
                            continue;
                        }
                        log.info("Reading local log: {}", path);
                        try (Stream<String> lines = fileOpener.openLog(path.toString())) {
                            stats.acceptAll(lines, parser, fromDate, toDate);
                        }
                        Path fileNamePath = path.getFileName();
                        if (fileNamePath == null) {
                            reportFiles.add(path.toString());
                        } else {
                            reportFiles.add(fileNamePath.toString());
                        }
                    }
                }
            }
            if (stats.getCountLines() == 0) {
                System.err.println("No log lines were processed (check paths / filters)");
                System.exit(2);
            }

            LogReport report = LogReportMapper.fromStats(stats, reportFiles);

            Path out = Path.of(outputPath);
            validateOutputPath(out, format);

            String text = formatter.write(report);
            Files.writeString(out, text, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);

            log.info("Report written to {}", out.toAbsolutePath());
        } catch (IllegalArgumentException | IOException e) {
            System.err.println(e.getMessage());
            log.error("Usage error", e);
            System.exit(2);
        } catch (Exception e) {
            log.error("Unexpected error", e);
            System.err.println("Unexpected error: " + e.getMessage());
            System.exit(1);
        }
    }

    private void ensureSupportedExtension(String url) {
        String lower = url.toLowerCase();
        if (!(lower.endsWith(".log") || lower.endsWith(".txt"))) {
            throw new IllegalArgumentException("Remote file must have .log or .txt extension: " + url);
        }
    }

    /** Проверка пути вывода */
    private void validateOutputPath(Path out, String format) throws IOException {
        Path fileNamePath = out.getFileName();
        if (fileNamePath == null) {
            throw new IllegalArgumentException("Output path must contain file name: " + out);
        }
        String fileName = fileNamePath.toString().toLowerCase();
        String expectedExt =
                switch (format.toLowerCase()) {
                    case "json" -> ".json";
                    case "markdown" -> ".md";
                    case "adoc" -> ".ad";
                    default -> throw new IllegalArgumentException("Unsupported format: " + format);
                };

        if (!fileName.endsWith(expectedExt)) {
            throw new IllegalArgumentException(
                    "Output file extension must be " + expectedExt + " for format " + format);
        }

        if (Files.exists(out)) {
            throw new IllegalArgumentException("Output file already exists: " + out);
        }

        Path parent = out.getParent();
        if (parent != null) {
            if (!Files.exists(parent)) {
                throw new IllegalArgumentException("Output directory does not exist: " + parent);
            }
            if (!Files.isDirectory(parent)) {
                throw new IllegalArgumentException("Output parent is not a directory: " + parent);
            }
            if (!Files.isWritable(parent)) {
                throw new IllegalArgumentException("Output directory is not writable: " + parent);
            }
        }
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Application()).execute(args);
        System.exit(exitCode);
    }
}
