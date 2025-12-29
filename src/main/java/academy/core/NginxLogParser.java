package academy.core;

import academy.dto.LogEntry;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Парсит логи Nginx сервера */
public class NginxLogParser implements LogParser {

    @Override
    public LogEntry parse(String line) throws ParseException {
        String[] parts = line.split(" ");
        final int ipIdx = 0, dateIdx = 3, endDateShift = 9;
        final int nameIdx = 6, protocolIdx = 7, sizeIdx = 9, statusIdx = 8;
        if (parts.length < 10) {
            throw new ParseException("Bad log line" + line, 0);
        }
        String ip = parts[ipIdx];
        String rawDate = parts[dateIdx].substring(1, parts[dateIdx].length() - endDateShift);
        var formatter = DateTimeFormatter.ofPattern("d/MMM/yyyy", Locale.ENGLISH);
        LocalDate date = LocalDate.parse(rawDate, formatter);
        String name = parts[nameIdx];
        String protocol = parts[protocolIdx].replace("\"", "");
        int status = Integer.parseInt(parts[statusIdx]);
        int size = Integer.parseInt(parts[sizeIdx]);
        return new LogEntry(ip, date, name, protocol, status, size);
    }
}
