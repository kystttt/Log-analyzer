package academy.utils.formater;

import academy.dto.LogReport;
import academy.dto.RequestsPerDateStat;
import academy.dto.ResourceStat;
import academy.dto.ResponseCodeStat;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Переводит информацию лога к Adoc(ascii-doc) формату
 */
public class AdocOutputFormat implements OutputFormat {
    private static final DateTimeFormatter DATE_FMT =
        DateTimeFormatter.ofPattern("dd.MM.yyyy");

    /**
     * Расшифровка кодов ответов HTTP.
     */
    private static final Map<Integer, String> STATUS_NAMES = Map.ofEntries(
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
        Map.entry(503, "Service Unavailable")
    );

    @Override
    public String write(LogReport report) {
        StringBuilder sb = new StringBuilder();

        buildGeneralInfo(report, sb);
        sb.append("\n");
        buildResources(report, sb);
        sb.append("\n");
        buildResponseCodes(report, sb);
        sb.append("\n");

        return sb.toString();
    }

    private void buildGeneralInfo(LogReport report, StringBuilder sb) {
        sb.append("== Общая информация\n\n");

        String filesCell;
        if (report.files() == null || report.files().isEmpty()) {
            filesCell = "-";
        } else {
            filesCell = report.files().stream()
                .map(f -> "`" + f + "`")
                .collect(Collectors.joining(", "));
        }

        String fromDateStr = "-";
        String toDateStr   = "-";

        List<RequestsPerDateStat> dates = report.requestsPerDate();
        if (dates != null && !dates.isEmpty()) {
            Optional<LocalDate> min = dates.stream()
                .map(RequestsPerDateStat::date)
                .min(LocalDate::compareTo);
            Optional<LocalDate> max = dates.stream()
                .map(RequestsPerDateStat::date)
                .max(LocalDate::compareTo);

            fromDateStr = min.map(d -> d.format(DATE_FMT)).orElse("-");
            toDateStr   = max.map(d -> d.format(DATE_FMT)).orElse("-");
        }

        long   totalCount = report.totalRequestsCount();
        double avg        = report.responseSizeInBytes().average();
        double    max        = report.responseSizeInBytes().max();
        double p95        = report.responseSizeInBytes().p95();

        sb.append("|===\n");
        sb.append("|Метрика |Значение\n");
        sb.append("|Файл(-ы) |").append(filesCell).append("\n");
        sb.append("|Начальная дата |").append(fromDateStr).append("\n");
        sb.append("|Конечная дата |").append(toDateStr).append("\n");
        sb.append("|Количество запросов |").append(formatNumber(totalCount)).append("\n");
        sb.append("|Средний размер ответа |").append(formatNumber(avg)).append(" b\n");
        sb.append("|95p размера ответа |").append(formatNumber(p95)).append(" b\n");
        sb.append("|Макс. размер ответа |").append(formatNumber(max)).append(" b\n");
        sb.append("|===\n");
    }

    /**
     * Выводит запрашиваемые ресурсы
     */
    private void buildResources(LogReport report, StringBuilder sb) {
        sb.append("== Запрашиваемые ресурсы\n\n");

        sb.append("|===\n");
        sb.append("|Ресурс |Количество\n");

        for (ResourceStat res : report.resources()) {
            sb.append("|`")
                .append(res.resource())
                .append("` |")
                .append(formatNumber(res.totalRequestsCount()))
                .append("\n");
        }

        sb.append("|===\n");
    }

    /**
     * Выводит коды ответов
     */
    private void buildResponseCodes(LogReport report, StringBuilder sb) {
        sb.append("== Коды ответа\n\n");

        sb.append("|===\n");
        sb.append("|Код |Имя |Количество\n");

        for (ResponseCodeStat rc : report.responseCodes()) {
            String reason = STATUS_NAMES.getOrDefault(rc.code(), "-");
            sb.append("|")
                .append(rc.code())
                .append(" |")
                .append(reason)
                .append(" |")
                .append(formatNumber(rc.totalResponsesCount()))
                .append("\n");
        }

        sb.append("|===\n");
    }

    /**
     * Форматирует целое число в стиле 10_000.
     */
    private String formatNumber(long n) {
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

    /**
     * Перегрузка для double — округляем и дальше форматируем как long.
     */
    private String formatNumber(double n) {
        long rounded = Math.round(n);
        return formatNumber(rounded);
    }
}
