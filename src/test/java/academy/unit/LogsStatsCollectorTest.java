package academy.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import academy.core.LogsStatsCollector;
import academy.dto.LogEntry;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class LogsStatsCollectorTest {

    private LogsStatsCollector lscTest;

    @BeforeEach
    public void setUp() {
        lscTest = new LogsStatsCollector();
    }

    @Test
    void avgSizeValueTest() {
        LocalDate d = LocalDate.of(2025, 1, 1);

        for (int i = 0; i < 50; i++) {
            lscTest.accept(new LogEntry("127.0.0.1", d, "/r", "HTTP/1.1", 200, 60));
        }
        assertEquals(60.00, lscTest.getAvgSizeValue(), 0.0001);

        lscTest = new LogsStatsCollector();

        for (int i = 0; i < 122; i++) {
            lscTest.accept(new LogEntry("127.0.0.1", d, "/r", "HTTP/1.1", 200, 60));
        }
        lscTest.accept(new LogEntry("127.0.0.1", d, "/r", "HTTP/1.1", 200, 104));

        assertEquals(60.36, lscTest.getAvgSizeValue(), 0.0001);

        lscTest = new LogsStatsCollector();
        assertEquals(0.0, lscTest.getAvgSizeValue(), 0.0001);
    }

    @Test
    void getProtocolSortedTest() {
        LocalDate d = LocalDate.of(2025, 1, 1);

        lscTest.accept(new LogEntry("127.0.0.1", d, "/r", "HTTP/1.2", 200, 10));
        lscTest.accept(new LogEntry("127.0.0.1", d, "/r", "HTTP/1.1", 200, 10));
        lscTest.accept(new LogEntry("127.0.0.1", d, "/r", "HTTP/2.0", 200, 10));
        lscTest.accept(new LogEntry("127.0.0.1", d, "/r", "grpc", 200, 10));

        assertEquals(
                """
            HTTP/1.1
            HTTP/1.2
            HTTP/2.0
            grpc
            """,
                String.join("\n", lscTest.getProtocolsSorted()) + "\n");
    }

    @Test
    void getTopResourceBiggerThen10Test() {
        LocalDate d = LocalDate.of(2025, 1, 1);

        // helper
        addN(d, "microsoft.com", 631235);
        addN(d, "lala", 5415);
        addN(d, "netflix.com", 2415);
        addN(d, "acb.com", 2341);
        addN(d, "golangDOC", 421);
        addN(d, "springDoc.com", 321);
        addN(d, "a.b", 42);
        addN(d, "testhost1337.net", 21);
        addN(d, "ga", 3);
        addN(d, "g", 2);
        addN(d, "f", 1);

        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Long> e : lscTest.getTopResource().entrySet()) {
            sb.append(e.getKey()).append(" ").append(e.getValue()).append("\n");
        }

        assertEquals(
                """
            microsoft.com 631235
            lala 5415
            netflix.com 2415
            acb.com 2341
            golangDOC 421
            springDoc.com 321
            a.b 42
            testhost1337.net 21
            ga 3
            g 2
            """,
                sb.toString());
    }

    @Test
    void getTopResourceSmallerThen10Test() {
        LocalDate d = LocalDate.of(2025, 1, 1);

        addN(d, "microsoft.com", 631235);
        addN(d, "netflix.com", 2415);
        addN(d, "acb.com", 2341);
        addN(d, "golangDOC", 421);
        addN(d, "springDoc.com", 321);
        addN(d, "a.b", 42);
        addN(d, "testhost1337.net", 21);

        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Long> e : lscTest.getTopResource().entrySet()) {
            sb.append(e.getKey()).append(" ").append(e.getValue()).append("\n");
        }

        assertEquals(
                """
            microsoft.com 631235
            netflix.com 2415
            acb.com 2341
            golangDOC 421
            springDoc.com 321
            a.b 42
            testhost1337.net 21
            """,
                sb.toString());
    }

    private void addN(LocalDate d, String resource, int n) {
        for (int i = 0; i < n; i++) {
            lscTest.accept(new LogEntry("127.0.0.1", d, resource, "HTTP/1.1", 200, 10));
        }
    }
}
