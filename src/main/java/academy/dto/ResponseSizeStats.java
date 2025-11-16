package academy.dto;

/**
 * Хранит информцию о максимальном и среднем размеров логов в байтах, а также 95 перцентиль
 */
public record ResponseSizeStats(
    double average,
    double max,
    double p95
) {
}
