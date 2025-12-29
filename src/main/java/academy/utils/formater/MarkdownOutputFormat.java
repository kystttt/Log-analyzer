package academy.utils.formater;

import academy.dto.LogReport;
import academy.dto.ResourceStat;
import academy.dto.ResponseCodeStat;
import java.util.ArrayList;
import java.util.List;

/** Переводит информацию лога в формат Markdown */
public class MarkdownOutputFormat extends AbstractTextOutputFormat {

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

        GeneralInfo info = buildGeneralInfoData(report);

        String header1 = "Метрика";
        String header2 = "Значение";

        List<String[]> rows = new ArrayList<>();
        rows.add(new String[] {"Файл(-ы)", info.filesCell()});
        rows.add(new String[] {"Начальная дата", info.fromDateStr()});
        rows.add(new String[] {"Конечная дата", info.toDateStr()});
        rows.add(new String[] {"Количество запросов", formatNumber(info.totalCount())});
        rows.add(new String[] {"Средний размер ответа", formatNumber(info.avgSize()) + "b"});
        rows.add(new String[] {"Максимальный размер ответа", formatNumber(info.maxSize()) + "b"});
        rows.add(new String[] {"95p размера ответа", formatNumber(info.p95Size()) + "b"});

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
                .append(":|:")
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
}
