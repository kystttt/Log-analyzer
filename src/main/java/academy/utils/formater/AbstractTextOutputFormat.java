package academy.utils.formater;

import academy.dto.LogReport;
import academy.dto.RequestsPerDateStat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Общая логика для текстовых форматов отчёта */
public abstract class AbstractTextOutputFormat implements OutputFormat {

    protected static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    /** Расшифровка кодов ответов HTTP */
    protected static final Map<Integer, String> STATUS_NAMES = Map.ofEntries(
            Map.entry(200, "OK"),
            Map.entry(201, "Created"),
            Map.entry(204, "No Content"),
            Map.entry(301, "Moved Permanently"),
            Map.entry(302, "Found"),
            Map.entry(304, "Not Modified"),
            Map.entry(400, "Bad Request"),
            Map.entry(401, "Unauthorized"),
            Map.entry(403, "Forbidden"),
            Map.entry(404, "Not Found"),
            Map.entry(416, "Range Not Satisfiable"),
            Map.entry(500, "Internal Server Error"),
            Map.entry(502, "Bad Gateway"),
            Map.entry(503, "Service Unavailable"));

    /** Подготовленные данные для блока "Общая информация" */
    protected record GeneralInfo(
            String filesCell,
            String fromDateStr,
            String toDateStr,
            long totalCount,
            double avgSize,
            double maxSize,
            double p95Size) {}

    /** Считает все общие метрики, без привязки к Markdown/Adoc */
    protected GeneralInfo buildGeneralInfoData(LogReport report) {
        String filesCell;
        if (report.files() == null || report.files().isEmpty()) {
            filesCell = "-";
        } else {
            filesCell = report.files().stream().map(f -> "`" + f + "`").collect(Collectors.joining(", "));
        }

        String fromDateStr = "-";
        String toDateStr = "-";

        List<RequestsPerDateStat> dates = report.requestsPerDate();
        if (dates != null && !dates.isEmpty()) {
            Optional<LocalDate> min =
                    dates.stream().map(RequestsPerDateStat::date).min(LocalDate::compareTo);
            Optional<LocalDate> max =
                    dates.stream().map(RequestsPerDateStat::date).max(LocalDate::compareTo);

            fromDateStr = min.map(d -> d.format(DATE_FMT)).orElse("-");
            toDateStr = max.map(d -> d.format(DATE_FMT)).orElse("-");
        }

        long totalCount = report.totalRequestsCount();
        double avg = report.responseSizeInBytes().average();
        double max = report.responseSizeInBytes().max();
        double p95 = report.responseSizeInBytes().p95();

        return new GeneralInfo(filesCell, fromDateStr, toDateStr, totalCount, avg, max, p95);
    }

    /** Форматирует целое число в стиле 10_000 */
    protected String formatNumber(long n) {
        String s = Long.toString(n);
        StringBuilder res = new StringBuilder();
        int len = s.length();
        for (int i = 0; i < len; i++) {
            res.append(s.charAt(i));
            int left = len - i - 1;
            if (left > 0 && left % 3 == 0) {
                res.append('_');
            }
        }
        return res.toString();
    }

    /** Перегрузка для double — округляем и форматируем как long */
    protected String formatNumber(double n) {
        long rounded = Math.round(n);
        return formatNumber(rounded);
    }
}
