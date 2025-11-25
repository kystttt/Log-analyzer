package academy.utils.formater;

import academy.dto.LogReport;
import academy.dto.ResourceStat;
import academy.dto.ResponseCodeStat;

/** Переводит информацию лога к Adoc(ascii-doc) формату */
public class AdocOutputFormat extends AbstractTextOutputFormat {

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

        GeneralInfo info = buildGeneralInfoData(report);

        sb.append("|===\n");
        sb.append("|Метрика |Значение\n");
        sb.append("|Файл(-ы) |").append(info.filesCell()).append("\n");
        sb.append("|Начальная дата |").append(info.fromDateStr()).append("\n");
        sb.append("|Конечная дата |").append(info.toDateStr()).append("\n");
        sb.append("|Количество запросов |")
                .append(formatNumber(info.totalCount()))
                .append("\n");
        sb.append("|Средний размер ответа |")
                .append(formatNumber(info.avgSize()))
                .append(" b\n");
        sb.append("|95p размера ответа |").append(formatNumber(info.p95Size())).append(" b\n");
        sb.append("|Макс. размер ответа |").append(formatNumber(info.maxSize())).append(" b\n");
        sb.append("|===\n");
    }

    /** Выводит запрашиваемые ресурсы */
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

    /** Выводит коды ответов */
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
}
