package academy.core;

import java.text.ParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;


/**
 * Парсит переданные логи
 */
public class FileLog {
    private int countLines; ;
    private int maxSizeValue;
    private int sumSizes;
    private final Map<String, Integer> freq;
    private final Map<String, Integer> topResource;

    /**
     * Конструктор класса
     */
    public FileLog(){
        this.countLines = 0;
        this.maxSizeValue = Integer.MIN_VALUE;
        this.freq = new HashMap<>();
        this.topResource = new HashMap<>();
        this.sumSizes = 0;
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
            String responseCode = parts[8];
            String resourceName = parts[6];
            if (maxSizeValue < curSizeValue){
                maxSizeValue = curSizeValue;
            }
            int oldValueFreq = freq.getOrDefault(responseCode, 0);
            int oldValueTop = topResource.getOrDefault(resourceName, 0);
            freq.put(responseCode, oldValueFreq + 1);
            topResource.put(resourceName, oldValueTop + 1);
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
    public Map<String, Integer> getFreq(){return freq;}

    /**
     * Геттер для топа ресурсов
     * @return возврвщает топ ресурсов
     */
    public Map<String, Integer> getTopResource() {return topResource;}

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
}
