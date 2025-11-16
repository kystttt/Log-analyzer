package academy.acceptance;

import academy.core.LogParser;
import academy.core.LogsStatsCollector;
import academy.core.NginxLogParser;
import academy.dto.LogEntry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.text.ParseException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class LogFileParsingTest {

    @Test
    @DisplayName("На вход передан валидный локальный log-файл (одна строка)")
    void localFileProcessingTest() throws ParseException {
        LogParser parser = new NginxLogParser();

        String line =
            "93.180.71.3 - - [17/May/2015:08:05:32 +0000] "
                + "\"GET /downloads/product_1 HTTP/1.1\" 304 310 \"-\" "
                + "\"Debian APT-HTTP/1.3\"";

        LogEntry entry = parser.parse(line);
        assertEquals("93.180.71.3", entry.ip());
        assertEquals(LocalDate.of(2015, 5, 17), entry.date());
        assertEquals("/downloads/product_1", entry.name());
        assertEquals("HTTP/1.1", entry.protocol());
        assertEquals(304, entry.status());
        assertEquals(310, entry.size());
    }

    @Test
    @DisplayName("acceptAll фильтрует строки по диапазону дат --from / --to")
    void localFileProcessingAndFilteringTest() {
        LogsStatsCollector stats = new LogsStatsCollector();
        LogParser parser = new NginxLogParser();

        List<String> lines = List.of(
            "93.180.71.3 - - [01/May/2015:08:05:32 +0000] \"GET /r HTTP/1.1\" 200 100 \"-\" \"ua\"",
            "93.180.71.3 - - [10/May/2015:08:05:32 +0000] \"GET /r HTTP/1.1\" 200 100 \"-\" \"ua\"",
            "93.180.71.3 - - [20/May/2015:08:05:32 +0000] \"GET /r HTTP/1.1\" 200 100 \"-\" \"ua\""
        );

        stats.acceptAll(lines.stream(), parser,
            LocalDate.of(2015, 5, 5),
            LocalDate.of(2015, 5, 15));
        assertEquals(1, stats.getCountLines());
    }

    @Test
    @DisplayName("acceptAll пропускает битые строки и логирует WARN")
    void damagedLocalFileProcessingTest() {
        LogsStatsCollector stats = new LogsStatsCollector();
        LogParser parser = new NginxLogParser();

        List<String> lines = List.of(
            "93.180.71.3 - - [17/May/2015:08:05:32 +0000] \"GET /r HTTP/1.1\" 200 100 \"-\" \"ua\"",
            "THIS IS BROKEN LINE",
            "93.180.71.3 - - [17/May/2015:08:05:32 +0000] \"GET /r HTTP/1.1\" 200 100 \"-\" \"ua\""
        );
        stats.acceptAll(lines.stream(), parser, null, null);
        assertEquals(2, stats.getCountLines());
    }
}
