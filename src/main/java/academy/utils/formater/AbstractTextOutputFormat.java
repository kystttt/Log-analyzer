package academy.utils.formater;

import academy.dto.LogReport;
import academy.dto.RequestsPerDateStat;
import java.net.HttpURLConnection;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Общая логика для текстовых форматов отчёта */
public abstract class AbstractTextOutputFormat implements OutputFormat {

    protected static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final String EMPTY_CELL = "-";

    /** Расшифровка кодов ответов HTTP */
    protected static final Map<Integer, String> STATUS_NAMES = Map.ofEntries(
            Map.entry(HttpURLConnection.HTTP_OK, "OK"),
            Map.entry(HttpURLConnection.HTTP_CREATED, "Created"),
            Map.entry(HttpURLConnection.HTTP_NO_CONTENT, "No Content"),
            Map.entry(HttpURLConnection.HTTP_MOVED_PERM, "Moved Permanently"),
            Map.entry(HttpURLConnection.HTTP_MOVED_TEMP, "Found"),
            Map.entry(HttpURLConnection.HTTP_NOT_MODIFIED, "Not Modified"),
            Map.entry(HttpURLConnection.HTTP_BAD_REQUEST, "Bad Request"),
            Map.entry(HttpURLConnection.HTTP_UNAUTHORIZED, "Unauthorized"),
            Map.entry(HttpURLConnection.HTTP_FORBIDDEN, "Forbidden"),
            Map.entry(HttpURLConnection.HTTP_NOT_FOUND, "Not Found"),
            Map.entry(416, "Range Not Satisfiable"),
            Map.entry(HttpURLConnection.HTTP_INTERNAL_ERROR, "Internal Server Error"),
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
        String filesCell = Optional.ofNullable(report.files())
                .filter(files -> !files.isEmpty())
                .map(files -> files.stream().map(f -> "`" + f + "`").collect(Collectors.joining(", ")))
                .orElse(EMPTY_CELL);

        String fromDateStr = Optional.ofNullable(report.requestsPerDate())
                .filter(list -> !list.isEmpty())
                .flatMap(list -> list.stream().map(RequestsPerDateStat::date).min(LocalDate::compareTo))
                .map(d -> d.format(DATE_FMT))
                .orElse(EMPTY_CELL);

        String toDateStr = Optional.ofNullable(report.requestsPerDate())
                .filter(list -> !list.isEmpty())
                .flatMap(list -> list.stream().map(RequestsPerDateStat::date).max(LocalDate::compareTo))
                .map(d -> d.format(DATE_FMT))
                .orElse(EMPTY_CELL);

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
