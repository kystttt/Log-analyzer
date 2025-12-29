package academy.utils;

import academy.utils.formater.AdocOutputFormat;
import academy.utils.formater.JsonOutputFormat;
import academy.utils.formater.MarkdownOutputFormat;
import academy.utils.formater.OutputFormat;

/** Фабрика, которая возвращает нужный нам формат */
public class OutputFormatterFactory {

    public OutputFormat get(String rawFormat) {
        return get(ReportFormat.parse(rawFormat));
    }

    /**
     * Выбирает нужный формат
     *
     * @param format введеное значение с флагом --format|-f
     */
    public OutputFormat get(ReportFormat format) {
        return switch (format) {
            case JSON -> new JsonOutputFormat();
            case MARKDOWN -> new MarkdownOutputFormat();
            case ADOC -> new AdocOutputFormat();
        };
    }
}
