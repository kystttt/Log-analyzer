package academy.utils;

import java.io.IOException;

/** Кастомное исключение для WebLogOpener */
public class LogOpenException extends IOException {
    public LogOpenException(String message) {
        super(message);
    }

    public LogOpenException(String message, Throwable cause) {
        super(message, cause);
    }
}
