package academy.core;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Парсит переданные логи
 */
public class FileLog {
    private int countLines; ;
    private int maxValue;
    private int avgValue;
    private Map<String, Integer> freq;

    /**
     * Конструктор класса
     */
    public FileLog(){
        this.countLines = 0;
        this.maxValue = Integer.MIN_VALUE;
        this.avgValue = Integer.MIN_VALUE;
        this.freq = new HashMap<>();
    }

    public void parse(Stream<String> streamer){
        streamer.forEach(this::parseLine);
    }

    private void parseLine(String line){
        String[] parts = line.split(" ");
        if (parts.length < 8){
            return;
        }
        countLines++;
    }

    /**
     * Геттер для количества строк
     * @return возвращает количество строк
     */
    public int getCountLines(){return countLines;}
}
