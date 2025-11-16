package academy.IO;

import java.io.IOException;
import java.util.stream.Stream;

/**
 * Контракт для открытия лога
 */
public interface LogOpener {

    /**
     * Метод чтения файла
     * @param filePath путь до файла
     */
    Stream<String> openLog(String filePath) throws Exception;
}
