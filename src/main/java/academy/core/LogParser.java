package academy.core;

import academy.dto.LogEntry;
import java.text.ParseException;

/** Контракт для парсеров */
public interface LogParser {

    /**
     * Парсит полученный лог
     *
     * @param line лог в виде строки формата String
     * @return возвращает объект LogEntry
     * @throws ParseException в случае ошибки возвращает исключение
     */
    LogEntry parse(String line) throws ParseException;
}
