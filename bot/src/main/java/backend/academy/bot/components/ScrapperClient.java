package backend.academy.bot.components;

import backend.academy.bot.dto.AddLinkRequest;
import backend.academy.bot.dto.ApiErrorResponse;
import backend.academy.bot.dto.LinkResponse;
import backend.academy.bot.dto.LinkUpdate;
import backend.academy.bot.dto.ListLinksResponse;
import backend.academy.bot.dto.RemoveLinkRequest;
import backend.academy.bot.exception.ScrapperResponseException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import java.util.Collections;
import java.util.List;

@Component
@Slf4j
public class ScrapperClient {
    private final RestClient restClient;
    private final ObjectMapper objectMapper;


    @Autowired
    public ScrapperClient(RestClient.Builder builder, @Value("${scrapper.base-url}") String scrapperBaseUrl, ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.restClient = builder.baseUrl(scrapperBaseUrl).build();
    }

    public void registerChat(long chatId) {
        try {
            restClient.post()
                .uri("/tg-chat/{id}", chatId)
                .retrieve()
                .toBodilessEntity();
        } catch (HttpClientErrorException e) {;
            throw getEx(e);
        }
    }

    public List<LinkResponse> getTrackedLinks(long chatId) {
        try {
            return restClient.get()
                .uri("/links")
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .retrieve()
                .body(ListLinksResponse.class)
                .links();
        } catch (HttpClientErrorException e) {;
            throw getEx(e);
        }
    }

    public void addTrackedLink(long chatId, String link, List<String> tags, List<String> filters) {
        try {
            restClient.post()
                .uri("/links")
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .body(new AddLinkRequest(link, tags, filters))
                .retrieve()
                .toBodilessEntity();
        } catch (HttpClientErrorException e) {;
            throw getEx(e);
        }
    }

    public void removeTrackedLink(long chatId, String link) {
        try {
            restClient.method(HttpMethod.DELETE)
                .uri("/links")
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .body(new RemoveLinkRequest(link))
                .retrieve()
                .toBodilessEntity();
        } catch (HttpClientErrorException e) {;
            throw getEx(e);
        }
    }

    public ScrapperResponseException getEx(HttpClientErrorException e) {
        try {
            ApiErrorResponse error = objectMapper.readValue(e.getResponseBodyAsString(), ApiErrorResponse.class);
            log.info(error.description());
            return new ScrapperResponseException(error.description());
        }
        catch (Exception ex) {
            log.error(ex.getMessage());
        }
        return null;
    }
}
