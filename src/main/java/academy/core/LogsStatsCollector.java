package academy.core;

import academy.dto.LogEntry;
import academy.utils.DateRange;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class LogsStatsCollector {
    private final LogsStatsAccumulator acc = new LogsStatsAccumulator();
    private final LogLinesProcessor processor = new LogLinesProcessor();

    public void acceptAll(Stream<String> lines, LogParser parser, LocalDate from, LocalDate to) {
        processor.process(lines, parser, DateRange.of(from, to), acc);
    }

    public void accept(LogEntry entry) {
        acc.accept(entry);
    }

    public long getCountLines() {
        return acc.countLines();
    }

    public Map<Integer, Long> getFreq() {
        return acc.statusFreq();
    }

    public Map<String, Long> getTopResource() {
        return acc.topResources(10);
    }

    public double getMaxSizeValue() {
        return acc.maxSize();
    }

    public double getAvgSizeValue() {
        return acc.avgSize();
    }

    public double getSizeP95() {
        return acc.p95Size();
    }

    public Map<LocalDate, Long> getDateCounts() {
        return acc.dateCounts();
    }

    public Map<LocalDate, Double> getDateStat() {
        return acc.datePercents();
    }

    public List<String> getProtocolsSorted() {
        return acc.protocolsSorted();
    }
}
