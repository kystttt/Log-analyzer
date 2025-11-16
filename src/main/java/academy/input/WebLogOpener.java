package academy.input;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.stream.Stream;

/**
 * Класс, который отвечает за открытие лога по введенной ссылке
 */
public class WebLogOpener implements LogOpener {

    /**
     * Соблюдаем контракт
     * @param uri путь до файла
     */
    @Override
    public Stream<String> openLog(String uri)throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(uri))
            .build();
        HttpResponse<Stream<String>> response =
            client.send(request, HttpResponse.BodyHandlers.ofLines());
        int code = response.statusCode();
        if (code != 200) {
            throw new IOException("Remote server returned status " + code + " for " + uri);
        }
        return response.body();
    }
}
