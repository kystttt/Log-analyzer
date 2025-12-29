package academy.core;

import academy.dto.LogEntry;
import academy.utils.DateRange;
import java.text.ParseException;
import java.time.LocalDate;
import java.util.stream.Stream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

final class LogLinesProcessor {
    private static final Logger log = LogManager.getLogger(LogLinesProcessor.class);

    void process(Stream<String> lines, LogParser parser, DateRange range, LogsStatsAccumulator acc) {
        lines.forEach(line -> {
            try {
                LogEntry entry = parser.parse(line);

                LocalDate d = entry.date();
                if (range != null && !range.contains(d)) {
                    return;
                }

                acc.accept(entry);
            } catch (ParseException e) {
                log.warn("Bad log line, skipped: {}", line);
            }
        });
    }
}
