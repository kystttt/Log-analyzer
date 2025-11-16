package academy.dto;

/**
 * Хранит информацию о кодах ответа из лога
 */
public record ResponseCodeStat(
    int code,
    long totalResponsesCount
) {
}
