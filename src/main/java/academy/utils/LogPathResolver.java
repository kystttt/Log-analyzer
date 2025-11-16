package academy.utils;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Отвечать за путь до логов
 */
public class LogPathResolver {

    private static boolean isSupported(Path path) {
        String name = path.getFileName().toString().toLowerCase();
        return name.endsWith(".log") || name.endsWith(".txt");
    }

    /**
     * Проверяет, путь - ссылка или нет
     * @param path проверяемый путь
     * @return true в случае, если путь удаленный
     */
    public boolean isRemote(String path) {
        return path.startsWith("http://") || path.startsWith("https://");
    }

    /**
     * Разворачивает локальный путь или glob-паттерн (tmp/*.log)
     * в список конкретных файлов
     */
    public List<Path> resolveLocal(String pattern) throws IOException {
        String normalized = pattern.replace("\\", "/");
        PathMatcher matcher = FileSystems.getDefault()
            .getPathMatcher("glob:" + normalized);
        String baseDirString = extractBaseDir(normalized);
        Path baseDir = Paths.get(baseDirString).toAbsolutePath();
        if (!Files.exists(baseDir) || !Files.isDirectory(baseDir)) {
            throw new IOException("No files match pattern: " + pattern);
        }
        List<Path> matches = new ArrayList<>();
        try (var stream = Files.walk(baseDir)) {
            stream
                .filter(Files::isRegularFile)
                .forEach(p -> {
                    String rel = baseDir.relativize(p).toString().replace("\\", "/");
                    String forMatch = baseDirString.equals(".")
                        ? rel
                        : baseDirString + "/" + rel;
                    if (matcher.matches(FileSystems.getDefault().getPath(forMatch))) {
                        matches.add(p);
                    }
                });
        }

        if (matches.isEmpty()) {
            throw new IOException("No files match pattern: " + pattern);
        }
        for (Path p : matches) {
            if (!isSupported(p)) {
                throw new IOException("Unsupported file format: " + p);
            }
        }
        return matches;
    }

    /**
     * Определяет базовую директорию
     */
    private static String extractBaseDir(String normalizedPattern) {
        int wildcardIdx = indexOfWildcard(normalizedPattern);
        if (wildcardIdx == -1) {
            Path p = Paths.get(normalizedPattern);
            Path parent = p.getParent();
            return parent != null ? parent.toString() : ".";
        }

        int slashBeforeWildcard = normalizedPattern.lastIndexOf('/', wildcardIdx);
        if (slashBeforeWildcard == -1) {
            return ".";
        } else {
            return normalizedPattern.substring(0, slashBeforeWildcard);
        }
    }

    /**
     * Ищет позицию первого символа подстановки в заданном шаблоне
     */
    private static int indexOfWildcard(String s) {
        int i1 = s.indexOf('*');
        int i2 = s.indexOf('?');
        int i3 = s.indexOf('[');
        int i4 = s.indexOf('{');
        int idx = -1;
        for (int i : new int[]{i1, i2, i3, i4}) {
            if (i != -1 && (idx == -1 || i < idx)) {
                idx = i;
            }
        }
        return idx;
    }

    /**
     * Разворачивает локальный путь в список имён файлов
     * @param pattern путь
     * @return возвращает лист со списком имён файлов
     */
    public List<String> resolveLocalNames(String pattern) throws IOException {
        return resolveLocal(pattern).stream()
            .map(p -> p.getFileName().toString())
            .toList();
    }
}
