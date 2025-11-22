package academy.dto;

import java.time.LocalDate;

/**
 * Используется для хранения распаршенного лога
 */
public record LogEntry(
    String ip,
    LocalDate date,
    String name,
    String protocol,
    int status,
    int size
) {
}
