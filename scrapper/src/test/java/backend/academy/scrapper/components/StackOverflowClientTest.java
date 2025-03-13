package backend.academy.scrapper.components;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.*;

import backend.academy.scrapper.config.ScrapperConfig;
import backend.academy.scrapper.dto.StackOverflowResponse;
import backend.academy.scrapper.repository.SOUpdateRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

@WireMockTest(httpPort = 8083)
public class StackOverflowClientTest {

    private StackOverflowClient stackOverflowClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        ScrapperConfig config = new ScrapperConfig(
                null, new ScrapperConfig.StackOverflowCredentials("key", "token", "http://localhost:8083"));
        stackOverflowClient = new StackOverflowClient(RestClient.builder(), config, new SOUpdateRepository());
    }

    @Test
    @DisplayName("Обнаружение новых ответов на вопрос StackOverflow")
    void testStackOverflowUpdates() throws Exception {
        StackOverflowResponse response1 =
                new StackOverflowResponse(List.of(new StackOverflowResponse.StackOverflowItem(1L, 1L)));

        StackOverflowResponse response2 =
                new StackOverflowResponse(List.of(new StackOverflowResponse.StackOverflowItem(2L, 2L)));

        stubFor(get(urlMatching("/questions/123/answers.*"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody(objectMapper.writeValueAsString(response1))
                        .withHeader("Content-Type", "application/json")));

        stubFor(get(urlMatching("/questions/123/comments.*"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody(objectMapper.writeValueAsString(response1))
                        .withHeader("Content-Type", "application/json")));

        boolean hasUpdates = stackOverflowClient.checkForUpdates(123L);

        assertThat(hasUpdates).isFalse(); // при первом запросе по ссылке факт уведомления не должен регистрироваться

        stubFor(get(urlMatching("/questions/123/answers.*"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody(objectMapper.writeValueAsString(response2))
                        .withHeader("Content-Type", "application/json")));

        stubFor(get(urlMatching("/questions/123/comments.*"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody(objectMapper.writeValueAsString(response2))
                        .withHeader("Content-Type", "application/json")));

        hasUpdates = stackOverflowClient.checkForUpdates(123L);

        assertThat(hasUpdates).isTrue();
    }

    @Test
    @DisplayName("Ошибка API StackOverflow")
    void testStackOverflowApiError() {
        stubFor(get(urlMatching("/questions/123/answers.*"))
                .willReturn(aResponse().withStatus(500)));

        boolean hasUpdates = stackOverflowClient.checkForUpdates(123L);

        assertThat(hasUpdates).isFalse();
    }
}
