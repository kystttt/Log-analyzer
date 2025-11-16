package academy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ApplicationTest {

    @Test
    @DisplayName("Базовая проверка работоспособности программы (json отчёт по test-логам)")
    void happyPathTest() throws Exception {
        Path out = Files.createTempFile("report-", ".json");
        Files.delete(out);

        String logsPattern = "scripts/data/input/logs/part1.txt";

        int exitCode = new CommandLine(new Application())
            .execute("--path", logsPattern,
                "--format", "json",
                "--output", out.toString());

        assertEquals(0, exitCode);
        assertTrue(Files.exists(out));
        String content = Files.readString(out);
        assertTrue(content.contains("\"totalRequestsCount\""));
    }
}
