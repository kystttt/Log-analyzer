package academy.utils.formater;

import academy.dto.LogReport;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.util.DefaultIndenter;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/** Переводит информацию лога к Json формату */
public class JsonOutputFormat implements OutputFormat {
    private final ObjectMapper mapper;

    public JsonOutputFormat() {
        this.mapper = createMapper();
    }

    private static ObjectMapper createMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        return mapper;
    }

    private static DefaultPrettyPrinter createPrettyPrinter() {
        DefaultPrettyPrinter pp = new DefaultPrettyPrinter();
        pp.indentArraysWith(DefaultIndenter.SYSTEM_LINEFEED_INSTANCE);
        return pp;
    }

    @Override
    public String write(LogReport report) {
        try {
            return mapper.writer(createPrettyPrinter()).writeValueAsString(report);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Не удалось сериализовать в JSON", e);
        }
    }
}
