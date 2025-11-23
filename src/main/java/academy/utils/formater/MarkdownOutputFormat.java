package academy.utils.formater;

import academy.dto.LogReport;
import academy.dto.RequestsPerDateStat;
import academy.dto.ResourceStat;
import academy.dto.ResponseCodeStat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/** Переводит информацию лога в формат Markdown */
public class MarkdownOutputFormat implements OutputFormat {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    /** Расшифровка кодов ответов HTTP */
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
            Map.entry(503, "Service Unavailable"));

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

    /** Выводит общую информацию по статистике */
    private void buildGeneralInfo(LogReport report, StringBuilder sb) {
        sb.append("#### Общая информация\n\n");

        String filesCell = report.files().stream().map(f -> "`" + f + "`").collect(Collectors.joining(", "));
        if (filesCell.isEmpty()) {
            filesCell = "-";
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

        String header1 = "Метрика";
        String header2 = "Значение";

        List<String[]> rows = new ArrayList<>();
        rows.add(new String[] {"Файл(-ы)", filesCell});
        rows.add(new String[] {"Начальная дата", fromDateStr});
        rows.add(new String[] {"Конечная дата", toDateStr});
        rows.add(new String[] {"Количество запросов", formatNumber(totalCount)});
        rows.add(new String[] {"Средний размер ответа", formatNumber(avg) + "b"});
        rows.add(new String[] {"Максимальный размер ответа", formatNumber(max) + "b"});
        rows.add(new String[] {"95p размера ответа", formatNumber(p95) + "b"});

        int w1 = header1.length();
        int w2 = header2.length();
        for (String[] r : rows) {
            w1 = Math.max(w1, r[0].length());
            w2 = Math.max(w2, r[1].length());
        }
        sb.append("| ")
                .append(padCenter(header1, w1))
                .append(" | ")
                .append(padCenter(header2, w2))
                .append(" |\n");
        sb.append("|:")
                .append(repeat('-', w1))
                .append(":|:") // центрируем второй столбец
                .append(repeat('-', w2))
                .append(":|\n");
        for (String[] r : rows) {
            sb.append("| ")
                    .append(padRight(r[0], w1))
                    .append(" | ")
                    .append(padRight(r[1], w2))
                    .append(" |\n");
        }
    }

    /** Выводит запрашиваемые ресурсы */
    private void buildResources(LogReport report, StringBuilder sb) {
        sb.append("#### Запрашиваемые ресурсы\n\n");

        String header1 = "Ресурс";
        String header2 = "Количество";

        int w1 = header1.length();
        int w2 = header2.length();
        for (ResourceStat r : report.resources()) {
            w1 = Math.max(w1, ("`" + r.resource() + "`").length());
            w2 = Math.max(w2, formatNumber(r.totalRequestsCount()).length());
        }

        sb.append("| ")
                .append(padCenter(header1, w1))
                .append(" | ")
                .append(padCenter(header2, w2))
                .append(" |\n");

        sb.append("|:")
                .append(repeat('-', w1))
                .append(":|:")
                .append(repeat('-', w2))
                .append(":|\n");

        for (ResourceStat r : report.resources()) {
            sb.append("| ")
                    .append(padRight("`" + r.resource() + "`", w1))
                    .append(" | ")
                    .append(padLeft(formatNumber(r.totalRequestsCount()), w2))
                    .append(" |\n");
        }
    }

    /** Выводит инофрмацию по кодам ответов */
    private void buildResponseCodes(LogReport report, StringBuilder sb) {
        sb.append("#### Коды ответа\n\n");

        String header1 = "Код";
        String header2 = "Имя";
        String header3 = "Количество";

        int w1 = header1.length();
        int w2 = header2.length();
        int w3 = header3.length();

        for (ResponseCodeStat rc : report.responseCodes()) {
            String reason = STATUS_NAMES.getOrDefault(rc.code(), "-");
            w1 = Math.max(w1, String.valueOf(rc.code()).length());
            w2 = Math.max(w2, reason.length());
            w3 = Math.max(w3, formatNumber(rc.totalResponsesCount()).length());
        }

        sb.append("| ")
                .append(padCenter(header1, w1))
                .append(" | ")
                .append(padCenter(header2, w2))
                .append(" | ")
                .append(padCenter(header3, w3))
                .append(" |\n");
        sb.append("|:")
                .append(repeat('-', w1))
                .append(":|:")
                .append(repeat('-', w2))
                .append(":|:")
                .append(repeat('-', w3))
                .append(":|\n");
        for (ResponseCodeStat rc : report.responseCodes()) {
            String reason = STATUS_NAMES.getOrDefault(rc.code(), "-");
            sb.append("| ")
                    .append(padCenter(String.valueOf(rc.code()), w1))
                    .append(" | ")
                    .append(padCenter(reason, w2))
                    .append(" | ")
                    .append(padLeft(formatNumber(rc.totalResponsesCount()), w3))
                    .append(" |\n");
        }
    }

    private String padRight(String s, int width) {
        int diff = width - s.length();
        if (diff <= 0) return s;
        return s + " ".repeat(diff);
    }

    private String padLeft(String s, int width) {
        int diff = width - s.length();
        if (diff <= 0) return s;
        return " ".repeat(diff) + s;
    }

    private String padCenter(String s, int width) {
        int diff = width - s.length();
        if (diff <= 0) return s;
        int left = diff / 2;
        int right = diff - left;
        return " ".repeat(left) + s + " ".repeat(right);
    }

    private String repeat(char ch, int count) {
        return String.valueOf(ch).repeat(Math.max(0, count));
    }

    /** Форматирует целое число в стиле 10_000 */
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

    /** Перегрузка для double — округляем и форматируем как long */
    private String formatNumber(double n) {
        long rounded = Math.round(n);
        return formatNumber(rounded);
    }
}
