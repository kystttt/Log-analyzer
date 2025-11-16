package academy.dto;

import java.time.LocalDate;

/**
 * Хранит информацю о запросах по датам
 */
public record RequestsPerDateStat(
    LocalDate date,
    String weekday,
    long totalRequestsCount,
    double totalRequestsPercentage
) {}
