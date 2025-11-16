package academy.dto;

/**
 * Хранит информацию о ресурсах из логов
 */
public record ResourceStat(
    String resource,
    long totalRequestsCount
) {
}
