package backend.academy.scrapper.components;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.*;

import backend.academy.scrapper.config.ScrapperConfig;
import backend.academy.scrapper.dto.GitHubResponse;
import backend.academy.scrapper.repository.GitHubUpdateRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

@WireMockTest(httpPort = 8082)
public class GitHubClientTest {

    private GitHubClient gitHubClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        ScrapperConfig config =
                new ScrapperConfig(new ScrapperConfig.GithubCredentials("myToken", "http://localhost:8082"), null);
        gitHubClient = new GitHubClient(RestClient.builder(), config, new GitHubUpdateRepository());
    }

    @Test
    @DisplayName("Проверка что GitHub репозиторий существует")
    void test001() {
        stubFor(get(urlEqualTo("/repos/user/repo")).willReturn(aResponse().withStatus(200)));

        boolean exists = gitHubClient.repoExists("user", "repo");

        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Проверка что GitHub репозиторий не существует")
    void test002() {
        stubFor(get(urlEqualTo("/repos/user/repo")).willReturn(aResponse().withStatus(404)));

        boolean exists = gitHubClient.repoExists("user", "repo");

        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("Проверка наличия обновлений репозитория GitHub")
    void test003() throws Exception {
        stubFor(get(urlEqualTo("/repos/user/repo/activity?direction=desc&per_page=1"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody(objectMapper.writeValueAsString(List.of(new GitHubResponse(1L))))
                        .withHeader("Content-Type", "application/json")));

        boolean hasChanges = gitHubClient.repoHasChanges("user", "repo");

        assertThat(hasChanges).isFalse(); // при первом запросе по ссылке факт уведомления не должен регистрироваться

        stubFor(get(urlEqualTo("/repos/user/repo/activity?direction=desc&per_page=1"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody(objectMapper.writeValueAsString(List.of(new GitHubResponse(2L))))
                        .withHeader("Content-Type", "application/json")));

        hasChanges = gitHubClient.repoHasChanges("user", "repo");

        assertThat(hasChanges).isTrue();
    }
}
