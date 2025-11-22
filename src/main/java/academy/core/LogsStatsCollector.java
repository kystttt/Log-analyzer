package academy.core;

import academy.dto.LogEntry;
import java.text.ParseException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * Собирает нужную информацию из распаршенных логов
 */
public class LogsStatsCollector {
    private long countLines; ;
    private int maxSizeValue;
    private long sumSizes;
    private final Map<Integer, Long> freq = new HashMap<>();
    private final Map<String, Long> topResource = new HashMap<>();
    private final NavigableMap<Integer, Long> sizeFreq = new TreeMap<>();
    private final Set<String> codeUniq = new HashSet<>();
    private final Map<LocalDate, Long> dateFreq = new HashMap<>();

    /**
     * Собирает всю информацию по всем логам
     * @param lines строка лога
     * @param parser парсер
     */
    public void acceptAll(Stream<String> lines, LogParser parser){
        lines.forEach(line -> {
            try{
                LogEntry entry = parser.parse(line);
                this.accept(entry);
            } catch (ParseException e){

            }
        });
    }

    /**
     * Собирает основную статистику
     * @param entry распаршенный лог
     */
    public void accept(LogEntry entry){
        countLines++;
        int curSizeValue = entry.size();
        sumSizes += curSizeValue;
        if (maxSizeValue < curSizeValue){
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
     * @return возвращает количество строк
     */
    public long getCountLines(){return countLines;}

    /**
     * Геттер мапы с частотой встречаемости кодов ответа
     * @return возвращает мапу с количеством каждого кода ответа, который встречается в логах
     */
    public Map<Integer, Long> getFreq(){return freq;}

    /**
     * Высчитывает топ 10 ресурсов
     * @return возврвщает топ 10 ресурсов, отсортированный по убыванию
     */
    public Map<String, Long> getTopResource() {
        return topResource.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .limit(10)
            .collect(java.util.stream.Collectors.toMap(
                Map.Entry::getKey,
                Map.Entry::getValue,
                (a, b) -> a,
                LinkedHashMap::new
            ));
    }

    /**
     * Геттер максимального размера ответа от сервера
     * @return возвроащает максимальный ответ от сервера
     */
    public int getMaxSizeValue(){return maxSizeValue;}

    /**
     * Считает средний размер ответа от сервера
     * @return Возвращает средний размер от сервера в double, округленный до 2 знаков
     */
    public double getAvgSizeValue(){
        double res = (double) sumSizes / countLines;
        return Math.round(res * 100.0) / 100.0;
    }

    /**
     * Считает 95 перцентиль
     * @return возвращает размер равный 95 перцентеилю
     */
    public int getSizeP95(){
        if (countLines == 0 || sizeFreq.isEmpty()){
            return 0;
        }
        long thershold = (long) Math.ceil(countLines * 0.95);
        long cumulative = 0;
        for (Map.Entry<Integer, Long> entry : sizeFreq.entrySet()){
            cumulative += entry.getValue();
            if (cumulative >= thershold){
                return entry.getKey();
            }
        }
        return maxSizeValue;
    }

    /**
     * Считает сколько процентов составляет логи по дате
     * @return возвращает число дабл, которое означает процент от общего числа
     */
    private double calculPer(Long count){
        if (countLines == 0){
            return 0;
        }
        double res = (double) (100 * count) / countLines;
        return Math.round(res * 100.0) / 100.0;
    }

    /**
     * Считает сколько процентов занимают логи по всем датам в процентом соотношении
     * @return возвращает мапу с датами и их процентами от общего числа
     */
    public Map<LocalDate, Double> getDateStat(){
        Map<LocalDate, Double> dateStat = new LinkedHashMap<>();
        for (Map.Entry<LocalDate, Long> entry : dateFreq.entrySet()){
            dateStat.put(entry.getKey(), calculPer(entry.getValue()));
        }
        return dateStat;
    }

    /**
     * Подхватыавает используемые протоколы
     * @return возвращает множество с названиями протоколов, которые используются
     */
    public Set<String> getProtocolName(){return codeUniq;}
}
