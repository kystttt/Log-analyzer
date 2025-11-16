package academy.core;


import academy.dto.LogReport;
import academy.dto.RequestsPerDateStat;
import academy.dto.ResourceStat;
import academy.dto.ResponseCodeStat;
import academy.dto.ResponseSizeStats;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Подготовливает полный отчёт о всех логах
 */
public class LogReportMapper {

    public static LogReport fromStats(LogsStatsCollector stats, List<String> files){
        ResponseSizeStats sizeStats = new ResponseSizeStats(
            stats.getAvgSizeValue(),
            stats.getMaxSizeValue(),
            stats.getSizeP95()
        );

        List<ResourceStat> resources = stats.getTopResource().entrySet().stream()
            .map(e-> new ResourceStat(e.getKey(),e.getValue()))
            .toList();

        List<ResponseCodeStat> responseCodes = stats.getFreq().entrySet().stream()
            .map(e -> new ResponseCodeStat(e.getKey(), e.getValue()))
            .toList();

        Map<LocalDate, Double> datePercentMap = stats.getDateStat();
        Map<LocalDate, Long> dateCounts     = stats.getDateCounts();

        List<RequestsPerDateStat> requestsPerDate = datePercentMap.entrySet().stream()
            .map(e -> {
                LocalDate date = e.getKey();
                double percentage = e.getValue();
                long totalForDate = dateCounts.getOrDefault(date, 0L);

                DayOfWeek dow = date.getDayOfWeek();
                String weekday = dow.getDisplayName(TextStyle.FULL, Locale.ENGLISH);
                return new RequestsPerDateStat(
                    date,
                    weekday,
                    totalForDate,
                    percentage
                );
            })
            .toList();

        List<String> uniqueProtocols = stats.getProtocolsSorted();
        return new LogReport(
            files,
            stats.getCountLines(),
            sizeStats,
            resources,
            responseCodes,
            requestsPerDate,
            uniqueProtocols
        );
    }
}
