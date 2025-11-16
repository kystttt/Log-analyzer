package academy.utils.formater;

import academy.core.LogsStatsCollector;
import academy.dto.LogEntry;
import academy.dto.LogReport;

/**
 * Контракт для формата перед сохранением лога
 */
public interface OutputFormat {

    /**
     * Подводит под формат лога
     * @param report готовая информация по логу
     * @return возвращает лог в отформатированном представлении
     */
    String write(LogReport report);
}
