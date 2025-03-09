package backend.academy.bot.components;

import backend.academy.bot.exception.ScrapperResponseException;
import backend.academy.dto.AddLinkRequest;
import backend.academy.dto.ApiErrorResponse;
import backend.academy.dto.ListLinksResponse;
import backend.academy.dto.RemoveLinkRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
@SuppressFBWarnings({"REC_CATCH_EXCEPTION"})
public class ScrapperClient {
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Autowired
    public ScrapperClient(
            RestClient.Builder builder,
            @Value("${scrapper.base-url}") String scrapperBaseUrl,
            ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.restClient = builder.baseUrl(scrapperBaseUrl).build();
    }

    public void registerChat(long chatId) {
        try {
            restClient.post().uri("/tg-chat/{id}", chatId).retrieve().toBodilessEntity();
        } catch (HttpClientErrorException e) {
            throw getEx(e);
        }
    }

    public ListLinksResponse getTrackedLinks(long chatId) {
        try {
            return restClient
                    .get()
                    .uri("/links")
                    .header("Tg-Chat-Id", String.valueOf(chatId))
                    .retrieve()
                    .body(ListLinksResponse.class);
        } catch (HttpClientErrorException e) {
            throw getEx(e);
        }
    }

    public void addTrackedLink(long chatId, String link, List<String> tags, List<String> filters) {
        try {
            restClient
                    .post()
                    .uri("/links")
                    .header("Tg-Chat-Id", String.valueOf(chatId))
                    .body(new AddLinkRequest(link, tags, filters))
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException e) {
            throw getEx(e);
        }
    }

    public void removeTrackedLink(long chatId, String link) {
        try {
            restClient
                    .method(HttpMethod.DELETE)
                    .uri("/links")
                    .header("Tg-Chat-Id", String.valueOf(chatId))
                    .body(new RemoveLinkRequest(link))
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException e) {
            throw getEx(e);
        }
    }

    public ScrapperResponseException getEx(HttpClientErrorException e) {
        try {
            ApiErrorResponse error = objectMapper.readValue(e.getResponseBodyAsString(), ApiErrorResponse.class);
            log.info("Ошибка метода getEx в ScrapperClient: {}", error.description());
            return new ScrapperResponseException(error.description());
        } catch (Exception ex) {
            log.error("Ошибка: метод getEx в ScrapperClient");
        }
        return null;
    }
}
