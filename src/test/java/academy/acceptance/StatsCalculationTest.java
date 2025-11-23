package academy.acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import academy.core.LogReportMapper;
import academy.core.LogsStatsCollector;
import academy.dto.LogEntry;
import academy.dto.LogReport;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class StatsCalculationTest {

    @Test
    @DisplayName("Расчет статистики на основании небольшого набора LogEntry")
    void happyPathTest() {
        LogsStatsCollector stats = new LogsStatsCollector();

        LocalDate d = LocalDate.of(2025, 1, 1);
        for (int i = 1; i <= 20; i++) {
            int size = i * 10;
            LogEntry entry = new LogEntry(
                    "127.0.0.1", d, "/test/resource" + (i % 2), "HTTP/1.1", (i % 2 == 0) ? 200 : 404, size);
            stats.accept(entry);
        }

        LogReport report = LogReportMapper.fromStats(stats, List.of("test.log"));
        assertEquals(20, report.totalRequestsCount());
        assertEquals(105.0, report.responseSizeInBytes().average(), 0.0001);
        assertEquals(200, report.responseSizeInBytes().max());
        assertEquals(190.5, report.responseSizeInBytes().p95(), 0.0001);
        assertEquals(10L, report.resources().get(0).totalRequestsCount());
        assertEquals(10L, report.resources().get(1).totalRequestsCount());

        assertEquals(
                10L,
                report.responseCodes().stream()
                        .filter(rc -> rc.code() == 200)
                        .findFirst()
                        .orElseThrow()
                        .totalResponsesCount());

        assertEquals(
                10L,
                report.responseCodes().stream()
                        .filter(rc -> rc.code() == 404)
                        .findFirst()
                        .orElseThrow()
                        .totalResponsesCount());
    }
}
