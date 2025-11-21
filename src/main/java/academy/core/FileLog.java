package academy.core;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;


/**
 * Парсит переданные логи
 */
public class FileLog {
    private int countLines; ;
    private int maxSizeValue;
    private int sumSizes;
    private final Map<String, Long> freq;
    private final Map<String, Long> topResource;
    private final NavigableMap<Integer, Long> sizeFreq;
    private final Set<String> codeUniq;
    private final Map<String, Long> dateFreq;

    /**
     * Конструктор класса
     */
    public FileLog(){
        this.countLines = 0;
        this.maxSizeValue = Integer.MIN_VALUE;
        this.freq = new HashMap<>();
        this.topResource = new HashMap<>();
        this.sumSizes = 0;
        this.sizeFreq = new TreeMap<>();
        this.codeUniq = new HashSet<>();
        this.dateFreq = new HashMap<>();
    }

    public void parse(Stream<String> streamer){
        streamer.forEach(this::parseLine);
    }

    private void parseLine(String line){
        String[] parts = line.split(" ");
        if (parts.length < 10) {
            return;
        }
        try{
            countLines++;
            int curSizeValue = Integer.parseInt(parts[9]);
            sumSizes += curSizeValue;
            String dateCur = parts[3];
            String protocolName = parts[7];
            String responseCode = parts[8];
            String resourceName = parts[6];

            if (maxSizeValue < curSizeValue){
                maxSizeValue = curSizeValue;
            }
            if (protocolName.endsWith("\"")){
                protocolName = protocolName.substring(0, protocolName.length());
            }
            if (dateCur.startsWith("[")){
                dateCur = dateCur.substring(1, dateCur.length() - 9);
            }
            codeUniq.add(protocolName);
            Long dateCount = dateFreq.getOrDefault(dateCur, 0L);
            Long oldSizeValueFreq = sizeFreq.getOrDefault(curSizeValue, 0L);
            Long oldValueFreq = freq.getOrDefault(responseCode, 0L);
            Long oldValueTop = topResource.getOrDefault(resourceName, 0L);
            sizeFreq.put(curSizeValue, oldSizeValueFreq + 1);
            freq.put(responseCode, oldValueFreq + 1);
            topResource.put(resourceName, oldValueTop + 1);
            dateFreq.put(dateCur, dateCount + 1);
        }
        catch (NumberFormatException e){
            System.exit(2);
        }
    }

    /**
     * Геттер для количества строк
     * @return возвращает количество строк
     */
    public int getCountLines(){return countLines;}

    /**
     * Геттер мапы с частотой встречаемости кодов ответа
     * @return возвращает мапу с количеством каждого кода ответа, который встречается в логах
     */
    public Map<String, Long> getFreq(){return freq;}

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
    public Map<String, Double> getDateStat(){
        Map<String, Double> dateStat = new LinkedHashMap<>();
        for (Map.Entry<String, Long> entry : dateFreq.entrySet()){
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
