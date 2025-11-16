package academy.IO;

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

        return response.body();
    }
}
