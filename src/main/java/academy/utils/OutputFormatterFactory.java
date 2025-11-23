package academy.utils;

import academy.utils.formater.AdocOutputFormat;
import academy.utils.formater.JsonOutputFormat;
import academy.utils.formater.MarkdownOutputFormat;
import academy.utils.formater.OutputFormat;

/** Фабрика, которая возвращает нужный нам формат */
public class OutputFormatterFactory {

    /**
     * Выбирает нужный формат
     *
     * @param format введеное значение с флагом --format|-f
     */
    public OutputFormat get(String format) {
        return switch (format.toLowerCase()) {
            case "json" -> new JsonOutputFormat();
            case "markdown" -> new MarkdownOutputFormat();
            case "adoc" -> new AdocOutputFormat();
            default -> throw new IllegalArgumentException("Unsupported format: " + format);
        };
    }
}
