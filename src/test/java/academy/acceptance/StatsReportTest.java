package academy.acceptance;

import academy.dto.*;
import academy.utils.formater.AdocOutputFormat;
import academy.utils.formater.JsonOutputFormat;
import academy.utils.formater.MarkdownOutputFormat;
import academy.utils.formater.OutputFormat;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class StatsReportTest {

    private LogReport sampleReport() {
        ResponseSizeStats sizes = new ResponseSizeStats(123.45, 200, 190.0);

        List<ResourceStat> resources = List.of(
            new ResourceStat("/r1", 10),
            new ResourceStat("/r2", 5)
        );

        List<ResponseCodeStat> codes = List.of(
            new ResponseCodeStat(200, 12),
            new ResponseCodeStat(404, 3)
        );

        List<RequestsPerDateStat> perDate = List.of(
            new RequestsPerDateStat(LocalDate.of(2025, 1, 1), "Wednesday", 10, 66.67),
            new RequestsPerDateStat(LocalDate.of(2025, 1, 2), "Thursday", 5, 33.33)
        );

        List<String> files = List.of("file1.log", "file2.log");
        List<String> protocols = List.of("HTTP/1.1", "HTTP/2");

        return new LogReport(files, 15, sizes, resources, codes, perDate, protocols);
    }

    @Test
    @DisplayName("Сохранение статистики в формате JSON")
    void jsonTest() {
        OutputFormat f = new JsonOutputFormat();
        String out = f.write(sampleReport());

        assertTrue(out.contains("\"files\""));
        assertTrue(out.contains("\"totalRequestsCount\""));
        assertTrue(out.contains("\"responseSizeInBytes\""));
        assertTrue(out.contains("\"resources\""));
        assertTrue(out.contains("\"responseCodes\""));
    }

    @Test
    @DisplayName("Сохранение статистики в формате MARKDOWN")
    void markdownTest() {
        OutputFormat f = new MarkdownOutputFormat();
        String out = f.write(sampleReport());

        assertTrue(out.contains("#### Общая информация"));
        assertTrue(out.contains("Файл(-ы)"));
        assertTrue(out.contains("Коды ответа"));
    }

    @Test
    @DisplayName("Сохранение статистики в формате ADOC")
    void adocTest() {
        OutputFormat f = new AdocOutputFormat();
        String out = f.write(sampleReport());

        assertTrue(out.contains("== Общая информация"));
        assertTrue(out.contains("|==="));
        assertTrue(out.contains("== Запрашиваемые ресурсы"));
        assertTrue(out.contains("== Коды ответа"));
    }
}
