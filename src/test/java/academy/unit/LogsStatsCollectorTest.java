package academy.unit;

import academy.core.LogsStatsCollector;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class LogsStatsCollectorTest {
    LogsStatsCollector lscTest;
    StringBuilder tempStr;

    @BeforeEach
    public void setUp() {
        lscTest = new LogsStatsCollector();
        tempStr = new StringBuilder();
    }
    ;

    @Test
    void avgSizeValueTest() {
        lscTest.setSumSize(3000);
        lscTest.setCountLines(50);
        Assertions.assertEquals(60.00, lscTest.getAvgSizeValue());

        lscTest.setSumSize(7424);
        lscTest.setCountLines(123);
        Assertions.assertEquals(60.36, lscTest.getAvgSizeValue());

        lscTest.setSumSize(0);
        lscTest.setCountLines(0);
        Assertions.assertEquals(0.0, lscTest.getAvgSizeValue());
    }

    @Test
    void getProtocolSortedTest() {
        HashSet<String> setTest = new HashSet<>();
        setTest.add("HTTP/1.2");
        setTest.add("HTTP/1.1");
        setTest.add("HTTP/2.0");
        setTest.add("grpc");
        lscTest.setCodeUniq(setTest);
        List<String> lst = lscTest.getProtocolsSorted();

        for (String cur : lst) {
            tempStr.append(cur);
            tempStr.append("\n");
        }
        String answ = tempStr.toString();
        Assertions.assertEquals(
                """
            HTTP/1.1
            HTTP/1.2
            HTTP/2.0
            grpc
            """,
                answ);
    }

    @Test
    void getTopResourceBiggerThen10Test() {
        HashMap<String, Long> topR = new HashMap<>();
        topR.put("golangDOC", 421L);
        topR.put("acb.com", 2341L);
        topR.put("netflix.com", 2415L);
        topR.put("springDoc.com", 321L);
        topR.put("a.b", 42L);
        topR.put("testhost1337.net", 21L);
        topR.put("microsoft.com", 631235L);
        topR.put("f", 1L);
        topR.put("g", 2L);
        topR.put("ga", 3L);
        topR.put("lala", 5415L);
        lscTest.setTopResource(topR);
        for (Map.Entry<String, Long> entry : lscTest.getTopResource().entrySet()) {
            tempStr.append(entry.getKey());
            tempStr.append(" ");
            tempStr.append(entry.getValue().toString());
            tempStr.append("\n");
        }
        String top = tempStr.toString();
        Assertions.assertEquals(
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
                top);
    }

    @Test
    void getTopResourceSmallerThen10Test() {
        HashMap<String, Long> topR = new HashMap<>();
        topR.put("golangDOC", 421L);
        topR.put("acb.com", 2341L);
        topR.put("netflix.com", 2415L);
        topR.put("springDoc.com", 321L);
        topR.put("a.b", 42L);
        topR.put("testhost1337.net", 21L);
        topR.put("microsoft.com", 631235L);
        lscTest.setTopResource(topR);
        for (Map.Entry<String, Long> entry : lscTest.getTopResource().entrySet()) {
            tempStr.append(entry.getKey());
            tempStr.append(" ");
            tempStr.append(entry.getValue().toString());
            tempStr.append("\n");
        }
        String top = tempStr.toString();
        Assertions.assertEquals(
                """
            microsoft.com 631235
            netflix.com 2415
            acb.com 2341
            golangDOC 421
            springDoc.com 321
            a.b 42
            testhost1337.net 21
            """,
                top);
    }
}
