package academy.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Проверяет корректность и доступность пути вывода */
public final class OutputPathValidator {
    private OutputPathValidator() {}

    public static void validate(Path out, ReportFormat format) throws IOException {
        Path fileNamePath = out.getFileName();
        if (fileNamePath == null) {
            throw new IllegalArgumentException("Output path must contain file name: " + out);
        }

        String fileName = fileNamePath.toString().toLowerCase();
        if (!fileName.endsWith(format.extension())) {
            throw new IllegalArgumentException(
                    "Output file extension must be " + format.extension() + " for format " + format.cliName());
        }

        if (Files.exists(out)) {
            throw new IllegalArgumentException("Output file already exists: " + out);
        }

        Path parent = out.getParent();
        if (parent != null) {
            if (!Files.exists(parent)) throw new IllegalArgumentException("Output directory does not exist: " + parent);
            if (!Files.isDirectory(parent))
                throw new IllegalArgumentException("Output parent is not a directory: " + parent);
            if (!Files.isWritable(parent))
                throw new IllegalArgumentException("Output directory is not writable: " + parent);
        }
    }
}
