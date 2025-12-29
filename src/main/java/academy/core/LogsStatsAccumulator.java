package academy.core;

import academy.dto.LogEntry;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

final class LogsStatsAccumulator {
    private long countLines;
    private long sumSizes;
    private int maxSizeValue;

    private final Map<Integer, Long> statusFreq = new HashMap<>();
    private final Map<String, Long> resourceFreq = new HashMap<>();
    private final NavigableMap<Integer, Long> sizeFreq = new TreeMap<>();
    private final Set<String> protocols = new HashSet<>();
    private final Map<LocalDate, Long> dateFreq = new HashMap<>();

    void accept(LogEntry entry) {
        countLines++;

        int size = entry.size();
        sumSizes += size;
        if (size > maxSizeValue) maxSizeValue = size;

        protocols.add(entry.protocol());

        statusFreq.merge(entry.status(), 1L, Long::sum);
        resourceFreq.merge(entry.name(), 1L, Long::sum);
        sizeFreq.merge(size, 1L, Long::sum);
        dateFreq.merge(entry.date(), 1L, Long::sum);
    }

    long countLines() {
        return countLines;
    }

    Map<Integer, Long> statusFreq() {
        return Collections.unmodifiableMap(statusFreq);
    }

    Map<LocalDate, Long> dateCounts() {
        return Collections.unmodifiableMap(dateFreq);
    }

    Map<String, Long> topResources(int limit) {
        return resourceFreq.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(limit)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
    }

    double avgSize() {
        if (countLines == 0) return 0.0;
        return round2((double) sumSizes / countLines);
    }

    double maxSize() {
        return round2(maxSizeValue);
    }

    double p95Size() {
        return percentileFromFreq(sizeFreq, countLines, 0.95);
    }

    Map<LocalDate, Double> datePercents() {
        if (countLines == 0) return Map.of();
        return dateFreq.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> round2(100.0 * e.getValue() / countLines),
                        (a, b) -> a,
                        LinkedHashMap::new));
    }

    List<String> protocolsSorted() {
        return protocols.stream().sorted(LogsStatsAccumulator::compareProtocol).toList();
    }

    private static int compareProtocol(String a, String b) {
        boolean aHttp = a.startsWith("HTTP/");
        boolean bHttp = b.startsWith("HTTP/");
        if (aHttp && !bHttp) return -1;
        if (!aHttp && bHttp) return 1;

        if (aHttp && bHttp) {
            String[] pa = a.substring(5).split("\\.");
            String[] pb = b.substring(5).split("\\.");

            int majorA = Integer.parseInt(pa[0]);
            int majorB = Integer.parseInt(pb[0]);
            int cmpMajor = Integer.compare(majorA, majorB);
            if (cmpMajor != 0) return cmpMajor;

            int minorA = pa.length > 1 ? Integer.parseInt(pa[1]) : 0;
            int minorB = pb.length > 1 ? Integer.parseInt(pb[1]) : 0;
            int cmpMinor = Integer.compare(minorA, minorB);
            if (cmpMinor != 0) return cmpMinor;
        }
        return a.compareTo(b);
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    private static int valueAtRank(NavigableMap<Integer, Long> freq, long rank) {
        long cumulative = 0;
        for (var e : freq.entrySet()) {
            cumulative += e.getValue();
            if (cumulative > rank) return e.getKey();
        }
        return freq.lastKey();
    }

    private static double percentileFromFreq(NavigableMap<Integer, Long> freq, long totalCount, double p) {
        if (totalCount == 0 || freq.isEmpty()) return 0.0;

        double pos = (totalCount - 1) * p;
        long lowerRank = (long) Math.floor(pos);
        long upperRank = (long) Math.ceil(pos);
        double fraction = pos - lowerRank;

        int lowerVal = valueAtRank(freq, lowerRank);
        int upperVal = valueAtRank(freq, upperRank);

        double result = (lowerVal == upperVal) ? lowerVal : lowerVal + (upperVal - lowerVal) * fraction;

        return round2(result);
    }
}
