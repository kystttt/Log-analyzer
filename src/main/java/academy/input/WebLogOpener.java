package academy.input;

import academy.utils.LogOpenException;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.stream.Stream;

/** Класс, который отвечает за открытие лога по введенной ссылке */
public class WebLogOpener implements LogOpener {

    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    /**
     * Соблюдаем контракт
     *
     * @param uri путь до файла
     */
    @Override
    public Stream<String> openLog(String uri) throws IOException {
        HttpRequest request =
                HttpRequest.newBuilder().uri(URI.create(uri)).GET().build();

        final HttpResponse<Stream<String>> response;
        try {
            response = CLIENT.send(request, HttpResponse.BodyHandlers.ofLines());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new LogOpenException("Interrupted while reading remote log: " + uri, e);
        }

        int code = response.statusCode();
        if (code != 200) {
            throw new LogOpenException("Remote server returned status " + code + " for " + uri);
        }

        return response.body();
    }
}
