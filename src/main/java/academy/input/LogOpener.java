package academy.input;

import java.io.IOException;
import java.util.stream.Stream;

/** Контракт для открытия лога */
public interface LogOpener {

    /**
     * Метод чтения файла
     *
     * @param source путь до файла
     */
    Stream<String> openLog(String source) throws IOException;
}
