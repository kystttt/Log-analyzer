package academy.utils;

import academy.AppConfig;
import academy.core.LogParser;
import academy.core.LogReportMapper;
import academy.core.LogsStatsCollector;
import academy.input.LogOpener;
import academy.utils.formater.OutputFormat;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LogAnalyzerRunner {
    private static final Logger log = LogManager.getLogger(LogAnalyzerRunner.class);

    private final LogPathResolver resolver;
    private final LogOpener fileOpener;
    private final LogOpener webOpener;
    private final LogParser parser;
    private final OutputFormatterFactory formatterFactory;

    public LogAnalyzerRunner(
            LogPathResolver resolver,
            LogOpener fileOpener,
            LogOpener webOpener,
            LogParser parser,
            OutputFormatterFactory formatterFactory) {
        this.resolver = resolver;
        this.fileOpener = fileOpener;
        this.webOpener = webOpener;
        this.parser = parser;
        this.formatterFactory = formatterFactory;
    }

    public void run(AppConfig cfg) throws IOException {
        LocalDate from = cfg.range().from();
        LocalDate to = cfg.range().to();

        LogsStatsCollector stats = new LogsStatsCollector();
        List<String> reportFiles = new ArrayList<>();

        for (String p : cfg.paths()) {
            if (resolver.isRemote(p)) {
                ensureSupportedExtension(p);

                log.info("Reading remote log: {}", p);
                try (Stream<String> lines = webOpener.openLog(p)) {
                    stats.acceptAll(lines, parser, from, to);
                }
                reportFiles.add(p);
            } else {
                log.info("Resolving local pattern: {}", p);
                for (Path path : resolver.resolveLocal(p)) {
                    if (path == null) {
                        log.warn("Resolved path is null, skipping");
                        continue;
                    }
                    log.info("Reading local log: {}", path);
                    try (Stream<String> lines = fileOpener.openLog(path.toString())) {
                        stats.acceptAll(lines, parser, from, to);
                    }
                    Path fileName = path.getFileName();
                    reportFiles.add(fileName == null ? path.toString() : fileName.toString());
                }
            }
        }

        if (stats.getCountLines() == 0) {
            throw new IllegalArgumentException("No log lines were processed (check paths / filters)");
        }

        var report = LogReportMapper.fromStats(stats, reportFiles);

        OutputPathValidator.validate(cfg.outputPath(), cfg.format());

        OutputFormat formatter = formatterFactory.get(cfg.format().cliName());
        String text = formatter.write(report);

        Files.writeString(cfg.outputPath(), text, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
        log.info("Report written to {}", cfg.outputPath().toAbsolutePath());
    }

    private static void ensureSupportedExtension(String url) {
        String lower = url.toLowerCase();
        if (!(lower.endsWith(".log") || lower.endsWith(".txt"))) {
            throw new IllegalArgumentException("Remote file must have .log or .txt extension: " + url);
        }
    }
}
