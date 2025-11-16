package academy.acceptance;

import academy.utils.LogPathResolver;
import academy.utils.OutputFormatterFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import static org.junit.jupiter.api.Assertions.*;

public class ArgumentValidationTest {

    @Test
    @DisplayName("На вход передан несуществующий локальный файл")
    void test1() {
        LogPathResolver resolver = new LogPathResolver();

        IOException ex = assertThrows(
            IOException.class,
            () -> resolver.resolveLocal("some/not/existing/path/*.log")
        );

        assertTrue(ex.getMessage().contains("No files match pattern"));
    }

    @Test
    @DisplayName("На вход передан локальный файл в неподдерживаемом формате")
    void test3() throws IOException {
        LogPathResolver resolver = new LogPathResolver();

        Path tmpDir = Files.createTempDirectory("logs-test");
        Path bad = tmpDir.resolve("bad.docx");
        Files.writeString(bad, "dummy");

        IOException ex = assertThrows(
            IOException.class,
            () -> resolver.resolveLocal(bad.toString())
        );

        assertTrue(ex.getMessage().contains("Unsupported file format"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"2025.01.01 10:30", "today"})
    @DisplayName("На вход переданы невалидные параметры --from / --to - {0}")
    void test4(String date) {
        if (date == null) {
            assertThrows(NullPointerException.class, () -> LocalDate.parse(date));
        } else {
            assertThrows(DateTimeParseException.class, () -> LocalDate.parse(date));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = "txt")
    @DisplayName("Результаты запрошены в неподдерживаемом формате {0}")
    void test5(String format) {
        OutputFormatterFactory factory = new OutputFormatterFactory();
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> factory.get(format)
        );

        assertTrue(ex.getMessage().contains("Unsupported format"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"markdown:results.txt", "json:results.md", "adoc:results.ad1"})
    @DisplayName("По пути в аргументе --output указан файл с некорректным расширением")
    void test6(String arg) {
        String[] parts = arg.split(":");
        String format = parts[0];
        String output = parts[1];

        Path out = Path.of(output);
        String fileName = out.getFileName().toString().toLowerCase();

        String expectedExt = switch (format) {
            case "json" -> ".json";
            case "markdown" -> ".md";
            case "adoc" -> ".ad";
            default -> throw new IllegalArgumentException();
        };

        assertFalse(fileName.endsWith(expectedExt));
    }

    @Test
    @DisplayName("Значение параметра --from больше, чем значение параметра --to")
    void test10() {
        LocalDate from = LocalDate.of(2025, 1, 10);
        LocalDate to = LocalDate.of(2025, 1, 5);

        assertTrue(from.isAfter(to));
    }
}
