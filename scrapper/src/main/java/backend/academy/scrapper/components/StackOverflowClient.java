package backend.academy.scrapper.components;

import backend.academy.scrapper.config.ScrapperConfig;
import backend.academy.scrapper.dto.StackOverflowResponse;
import backend.academy.scrapper.repository.SOUpdateRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
public class StackOverflowClient {
    private final RestClient restClient;
    private final String apiKey;
    private final String accessToken;
    private final SOUpdateRepository updateRepository;

    @Autowired
    public StackOverflowClient(RestClient.Builder builder, ScrapperConfig config, SOUpdateRepository updateRepository) {
        this.updateRepository = updateRepository;
        this.restClient = builder.baseUrl(config.stackOverflow().url())
                .defaultHeaders(headers -> headers.set(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE))
                .build();
        this.apiKey = config.stackOverflow().key();
        this.accessToken = config.stackOverflow().accessToken();
    }

    public boolean checkForUpdates(Long questionId) {
        try {
            var answerResponse = restClient
                    .get()
                    .uri(
                            "/questions/{id}/answers?order=desc&sort="
                                    + "creation&site=stackoverflow&key={key}&access_token={token}",
                            questionId,
                            apiKey,
                            accessToken)
                    .retrieve()
                    .body(StackOverflowResponse.class);
            // &key={key}&access_token={token}
            var commentResponse = restClient
                    .get()
                    .uri(
                            "/questions/{id}/comments?order=desc&sort="
                                    + "creation&site=stackoverflow&key={key}&access_token={token}",
                            questionId,
                            apiKey,
                            accessToken)
                    .retrieve()
                    .body(StackOverflowResponse.class);

            Long latestAnswerId = answerResponse != null ? answerResponse.getLatestAnswerId() : -1L;
            Long latestCommentId = commentResponse != null ? commentResponse.getLatestCommentId() : -1L;

            Long currentLastAnswerId = updateRepository.getLastAnswerId(questionId);
            Long currentLastCommentId = updateRepository.getLastCommentId(questionId);

            if (!latestAnswerId.equals(currentLastAnswerId)) {
                updateRepository.updateLastAnswerId(questionId, latestAnswerId);
                updateRepository.updateLastCommentId(questionId, latestCommentId);
                return !currentLastCommentId.equals(-1L) && !currentLastAnswerId.equals(-1L);
            }

            if (!latestCommentId.equals(currentLastCommentId)) {
                updateRepository.updateLastCommentId(questionId, latestCommentId);
                return !currentLastCommentId.equals(-1L);
            }

            return false;

        } catch (HttpClientErrorException e) {
            log.error("Ошибка запроса StackOverflow API: {}", e.getMessage());
            return false;
        } catch (Exception e) {
            log.error("Неожиданный ответ от StackOverflow API: {}", e.getMessage());
            return false;
        }
    }
}
