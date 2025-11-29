package academy.core;

import academy.dto.LogEntry;
import java.text.ParseException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Собирает нужную информацию из распаршенных логов */
public class LogsStatsCollector {
    private static final Logger log = LogManager.getLogger(LogsStatsCollector.class);
    private long countLines;
    private int maxSizeValue;
    private int sumSizes;
    private final Map<Integer, Long> freq = new HashMap<>();
    private Map<String, Long> topResource = new HashMap<>();
    private final NavigableMap<Integer, Long> sizeFreq = new TreeMap<>();
    private Set<String> codeUniq = new HashSet<>();
    private final Map<LocalDate, Long> dateFreq = new HashMap<>();

    /**
     * Собирает всю информацию по всем логам
     *
     * @param lines строка лога
     * @param parser парсер
     */
    public void acceptAll(Stream<String> lines, LogParser parser, LocalDate from, LocalDate to) {
        lines.forEach(line -> {
            try {
                LogEntry entry = parser.parse(line);
                LocalDate d = entry.date();
                if (from != null && d.isBefore(from)) {
                    return;
                }
                if (to != null && d.isAfter(to)) {
                    return;
                }
                this.accept(entry);
            } catch (ParseException e) {
                log.warn("Bad log line, skipped: {}", line);
            }
        });
    }

    /**
     * Собирает основную статистику
     *
     * @param entry распаршенный лог
     */
    public void accept(LogEntry entry) {
        countLines++;
        int curSizeValue = entry.size();
        sumSizes += curSizeValue;
        if (maxSizeValue < curSizeValue) {
            maxSizeValue = curSizeValue;
        }
        codeUniq.add(entry.protocol());
        Long dateCount = dateFreq.getOrDefault(entry.date(), 0L);
        Long oldSizeValueFreq = sizeFreq.getOrDefault(curSizeValue, 0L);
        Long oldValueFreq = freq.getOrDefault(entry.status(), 0L);
        Long oldValueTop = topResource.getOrDefault(entry.name(), 0L);
        sizeFreq.put(curSizeValue, oldSizeValueFreq + 1);
        freq.put(entry.status(), oldValueFreq + 1);
        topResource.put(entry.name(), oldValueTop + 1);
        dateFreq.put(entry.date(), dateCount + 1);
    }

    /**
     * Геттер для количества строк
     *
     * @return возвращает количество строк
     */
    public long getCountLines() {
        return countLines;
    }

    /**
     * Геттер мапы с частотой встречаемости кодов ответа
     *
     * @return возвращает мапу с количеством каждого кода ответа, который встречается в логах
     */
    public Map<Integer, Long> getFreq() {
        return freq;
    }

    /**
     * Высчитывает топ 10 ресурсов
     *
     * @return возврвщает топ 10 ресурсов, отсортированный по убыванию
     */
    public Map<String, Long> getTopResource() {
        return topResource.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
    }

    public void setTopResource(Map<String, Long> top) {
        this.topResource = top;
    }

    /**
     * Геттер максимального размера ответа от сервера
     *
     * @return возвроащает максимальный ответ от сервера
     */
    public double getMaxSizeValue() {
        double res = maxSizeValue;
        return Math.round(res * 100.0) / 100.0;
    }

    /**
     * Считает средний размер ответа от сервера
     *
     * @return Возвращает средний размер от сервера в double, округленный до 2 знаков
     */
    public double getAvgSizeValue() {
        if (countLines == 0) {
            return 0.0;
        }
        double res = (double) sumSizes / countLines;
        return Math.round(res * 100.0) / 100.0;
    }

    public void setSumSize(int n) {
        if (n < 0) return;
        this.sumSizes = n;
    }

    /**
     * Сеттер для указания количества строк
     *
     * @param n количество строк
     */
    public void setCountLines(long n) {
        if (n < 0) return;
        this.countLines = n;
    }

    /**
     * Считает 95 перцентиль
     *
     * @return возвращает размер равный 95 перцентеилю
     */
    public double getSizeP95() {
        return getPercentileFromFreq(sizeFreq, countLines, 0.95);
    }

    /** Возвращаем значение размера ответа по его рангу */
    private int findValueAtRank(NavigableMap<Integer, Long> freq, long rank) {
        long cumulative = 0;
        for (Map.Entry<Integer, Long> e : freq.entrySet()) {
            cumulative += e.getValue();
            if (cumulative > rank) {
                return e.getKey();
            }
        }
        return freq.lastKey();
    }

    /** Считает перцентиль по распределению размеров */
    private double getPercentileFromFreq(NavigableMap<Integer, Long> freq, long totalCount, double p) {
        if (totalCount == 0 || freq.isEmpty()) {
            return 0.0;
        }

        double pos = (totalCount - 1) * p;
        long lowerRank = (long) Math.floor(pos);
        long upperRank = (long) Math.ceil(pos);
        double fraction = pos - lowerRank;

        int lowerVal = findValueAtRank(freq, lowerRank);
        int upperVal = findValueAtRank(freq, upperRank);

        if (lowerVal == upperVal) {
            return lowerVal;
        }

        double result = lowerVal + (upperVal - lowerVal) * fraction;
        return Math.round(result * 100.0) / 100.0;
    }

    /**
     * Считает сколько процентов составляет логи по дате
     *
     * @return возвращает число дабл, которое означает процент от общего числа
     */
    private double calculPer(Long count) {
        if (countLines == 0) {
            return 0;
        }
        double res = (double) (100 * count) / countLines;
        return Math.round(res * 100.0) / 100.0;
    }

    /**
     * Считает сколько процентов занимают логи по всем датам в процентом соотношении
     *
     * @return возвращает мапу с датами и их процентами от общего числа
     */
    public Map<LocalDate, Double> getDateStat() {
        return dateFreq.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .collect(Collectors.toMap(
                        Map.Entry::getKey, e -> calculPer(e.getValue()), (a, b) -> a, LinkedHashMap::new));
    }

    public void setCodeUniq(HashSet<String> st) {
        this.codeUniq = st;
    }

    /**
     * Геттер для мапы с количеством запросов в определенные даты
     *
     * @return возвращает мапу с количеством запросов в каждую дату
     */
    public Map<LocalDate, Long> getDateCounts() {
        return dateFreq;
    }

    /**
     * Сортирует уникальные протоколы
     *
     * @return возвращает лист с отсортированными протоколами
     */
    public List<String> getProtocolsSorted() {
        return codeUniq.stream()
                .sorted((a, b) -> {
                    boolean aHttp = a.startsWith("HTTP/");
                    boolean bHttp = b.startsWith("HTTP/");

                    if (aHttp && !bHttp) {
                        return -1;
                    }
                    if (!aHttp && bHttp) {
                        return 1;
                    }

                    if (aHttp && bHttp) {
                        String[] pa = a.substring(5).split("\\.");
                        String[] pb = b.substring(5).split("\\.");

                        int majorA = Integer.parseInt(pa[0]);
                        int majorB = Integer.parseInt(pb[0]);
                        int cmpMajor = Integer.compare(majorA, majorB);
                        if (cmpMajor != 0) {
                            return cmpMajor;
                        }

                        int minorA = pa.length > 1 ? Integer.parseInt(pa[1]) : 0;
                        int minorB = pb.length > 1 ? Integer.parseInt(pb[1]) : 0;
                        int cmpMinor = Integer.compare(minorA, minorB);
                        if (cmpMinor != 0) {
                            return cmpMinor;
                        }

                        return a.compareTo(b);
                    }

                    return a.compareTo(b);
                })
                .toList();
    }
}
