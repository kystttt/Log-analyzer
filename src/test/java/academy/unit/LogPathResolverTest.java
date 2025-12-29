package academy.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.utils.LogPathResolver;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class LogPathResolverTest {
    private final LogPathResolver resolver = new LogPathResolver();

    @Test
    void resolveLocal_shouldReturnMatchingLogFiles(@TempDir Path tempDir) throws Exception {
        Path logsDir = tempDir.resolve("logs");
        Files.createDirectories(logsDir);

        Path log1 = Files.createFile(logsDir.resolve("a.log"));
        Path log2 = Files.createFile(logsDir.resolve("b.txt"));
        Path other = Files.createFile(logsDir.resolve("c.json"));

        List<Path> result = resolver.resolveLocal(logsDir.toString().replace("\\", "/") + "/*.log");

        assertEquals(1, result.size());
        assertTrue(result.contains(log1));
        assertFalse(result.contains(log2));
        assertFalse(result.contains(other));
    }

    @Test
    void resolveLocal_shouldThrowIfNoFilesMatch(@TempDir Path tempDir) {
        String pattern = tempDir.toString().replace("\\", "/") + "/*.log";

        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> resolver.resolveLocal(pattern));

        assertTrue(ex.getMessage().contains("No files match pattern"));
    }

    @Test
    void isRemoteIncorrectTest() {
        assertFalse(resolver.isRemote("D:/logs/log.txt"));
        assertFalse(resolver.isRemote("logs/log.log"));
        assertFalse(resolver.isRemote("labuda/labuden.md"));
    }

    @Test
    void isRemoteCorrectTest() {
        assertTrue(resolver.isRemote("http://log.log"));
        assertTrue(resolver.isRemote("https://daleko/daleeeeko/logi/lejat/samLog.txt"));
    }
}
