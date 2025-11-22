package academy.core;

import academy.dto.LogEntry;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Парсит логи Nginx сервера
 */
public class NginxLogParser implements LogParser{

    @Override
    public LogEntry parse(String line) throws ParseException {
        String[] parts = line.split(" ");
        if (parts.length < 10){
            throw new ParseException("Bad log line" + line, 0);
        }
        String ip = parts[0];
        String rawDate = parts[3].substring(1, parts[3].length() - 9);
        var formatter = DateTimeFormatter.ofPattern(
            "dd/MMM/yyyy",
            Locale.ENGLISH
        );
        LocalDate date = LocalDate.parse(rawDate, formatter);
        String name = parts[6];
        String protocol = parts[7].replace("\"", "");
        int status = Integer.parseInt(parts[8]);
        int size = Integer.parseInt(parts[9]);
        return new LogEntry(ip, date, name, protocol, status, size);
    }
}
