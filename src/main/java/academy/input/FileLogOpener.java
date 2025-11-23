package academy.input;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.Stream;

/** Класс, который открывает лог с ПК по введеному пути */
public final class FileLogOpener implements LogOpener {

    /**
     * Соблюдаем контракт
     *
     * @param filePath путь до файла
     */
    @Override
    public Stream<String> openLog(String filePath) throws IOException {
        return Files.lines(Paths.get(filePath));
    }
}
