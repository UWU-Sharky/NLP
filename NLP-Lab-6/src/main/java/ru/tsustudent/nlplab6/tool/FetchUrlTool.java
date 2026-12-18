package ru.tsustudent.nlplab6.tool;

import okhttp3.*;
import org.jsoup.Jsoup;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;
import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class FetchUrlTool {

    private static final int MAX_BYTES = 5 * 1024 * 1024;;
    private static final int MAX_CHARS = 4000;

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .callTimeout(15, TimeUnit.SECONDS)
            .followRedirects(false)
            .followSslRedirects(false)
            .proxy(Proxy.NO_PROXY)
            .dns(this::resolvePublicAddresses)
            .build();

    @Tool(name = "fetchURL", description = "Получает текстовое содержимое веб-страницы по указанному пользователем HTTP или HTTPS URL." +
                    "Используй инструмент, когда пользователь просит открыть, прочитать или проанализировать страницу.")
    public String fetchURL(String url) {

        try {
            HttpUrl address = HttpUrl.get(url);
            log.info("Вызван fetchURL для домена: {}", address.host());
            log.info("Запрошенный URL: {}", address);
            if (!address.username().isEmpty()
                    || !address.password().isEmpty()
                    || address.port() != (address.isHttps() ? 443 : 80)) {

                return "Данный адрес запрещён.";
            }

            // Запрещаем прямое обращение по IP-адресу
            if (address.host().contains(":")
                    || address.host().matches("[0-9.]+")) {
                return "Используй публичное доменное имя.";
            }

            Request request = new Request.Builder()
                    .url(address)
                    .header("User-Agent", "NLP-Lab-6/1.0")
                    .get()
                    .build();

            try (Response response = client.newCall(request).execute()) {
                log.info("HTTP статус: {}", response.code());
                log.info("Content-Type: {}", response.header("Content-Type"));
                log.info("Location: {}", response.header("Location"));
                if (!response.isSuccessful()) {
                    return "Ошибка HTTP: " + response.code();
                }

                ResponseBody body = response.body();

                if (body == null) {
                    return "Сервер вернул пустой ответ.";
                }

                String contentType = response.header("Content-Type", "").split(";")[0]
                        .trim()
                        .toLowerCase(Locale.ROOT);
                log.info("Получен Content-Type: {}", contentType);
                if (!isTextContent(contentType)) {
                    return """
                            Получено бинарное или неизвестное содержимое.
                            Content-Type: %s.
                            Подумай ещё раз хорошенько.
                            Выбери текстовую веб-страницу.
                            """.formatted(contentType);
                }

                byte[] bytes = body.byteStream()
                        .readNBytes(MAX_BYTES + 1);

                if (bytes.length > MAX_BYTES) {
                    return "Размер страницы превышает допустимый.";
                }

                MediaType mediaType = body.contentType();

                String content = new String(
                        bytes,
                        mediaType == null
                                ? StandardCharsets.UTF_8
                                : mediaType.charset(StandardCharsets.UTF_8)
                );

                if (contentType.equals("text/html")
                        || contentType.equals("application/xhtml+xml")) {

                    content = Jsoup.parse(content).text();
                }

                if (content.length() > MAX_CHARS) {
                    content = content.substring(0, MAX_CHARS)
                            + "\n[Текст сокращён]";
                }
                log.info("Получено символов: {}", content.length());
                return content;
            }

        } catch (IllegalArgumentException e) {
            return "Некорректный URL.";
        } catch (SocketTimeoutException e) {
            return "Превышено время ожидания ответа.";
        } catch (IOException e) {
            return "Не удалось получить содержимое страницы.";
        }
    }

    private boolean isTextContent(String contentType) {

        return contentType.startsWith("text/")
                || contentType.equals("application/json")
                || contentType.equals("application/xml")
                || contentType.equals("application/xhtml+xml")
                || contentType.endsWith("+json")
                || contentType.endsWith("+xml");
    }

    private List<InetAddress> resolvePublicAddresses(String host)
            throws UnknownHostException {

        List<InetAddress> addresses = Dns.SYSTEM.lookup(host)
                .stream()
                .filter(this::isPublicAddress)
                .toList();

        if (addresses.isEmpty()) {
            throw new UnknownHostException("Адрес запрещён");
        }

        return addresses;
    }

    private boolean isPublicAddress(InetAddress address) {

        if (!(address instanceof Inet4Address)
                || address.isAnyLocalAddress()
                || address.isLoopbackAddress()
                || address.isLinkLocalAddress()
                || address.isSiteLocalAddress()
                || address.isMulticastAddress()) {
            return false;
        }

        byte[] ip = address.getAddress();

        int first = ip[0] & 255;
        int second = ip[1] & 255;

        return first != 0
                && first < 224
                && !(first == 100 && second >= 64 && second <= 127)
                && !(first == 198 && (second == 18 || second == 19))
                && !(first == 192 && second == 0);
    }
}