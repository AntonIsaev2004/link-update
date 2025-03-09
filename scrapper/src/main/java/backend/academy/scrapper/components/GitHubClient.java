package backend.academy.scrapper.components;

import backend.academy.scrapper.config.ScrapperConfig;
import backend.academy.scrapper.dto.GitHubResponse;
import backend.academy.scrapper.repository.GitHubUpdateRepository;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
public class GitHubClient {
    private final RestClient restClient;
    private final ScrapperConfig config;
    private final GitHubUpdateRepository updateRepository;

    @Autowired
    public GitHubClient(RestClient.Builder builder, ScrapperConfig config, GitHubUpdateRepository updateRepository) {
        this.updateRepository = updateRepository;
        this.restClient = builder.baseUrl(config.github().url()).build();
        this.config = config;
    }

    public boolean repoExists(String owner, String repo) {
        try {
            restClient
                    .get()
                    .uri("/repos/{owner}/{repo}", owner, repo)
                    .header(
                            HttpHeaders.AUTHORIZATION,
                            "token " + config.github().token())
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (HttpClientErrorException.NotFound e) {
            return false;
        } catch (HttpClientErrorException e) {
            log.error("Ошибка при обращении к GitHub API: {}/{}", owner, repo);
            return false;
        }
    }

    public boolean repoHasChanges(String owner, String repo) {
        try {
            log.info("Проверяю обновления по репозиторию {}/{}", owner, repo);

            List<GitHubResponse> updates = restClient
                    .get()
                    .uri("/repos/{owner}/{repo}/activity?direction=desc&per_page=1", owner, repo)
                    .header(
                            HttpHeaders.AUTHORIZATION,
                            "token " + config.github().token())
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<GitHubResponse>>() {});

            if (updates == null || updates.isEmpty()) {
                return false;
            }

            Long latestUpdateId = updates.getFirst().id();
            Long currentLastUpdateId = updateRepository.getLastUpdateId(owner, repo);
            log.info("github last update id: {}", latestUpdateId);
            log.info("our last update id: {}", updateRepository.getLastUpdateId(owner, repo));

            if (!latestUpdateId.equals(currentLastUpdateId)) {
                updateRepository.updateLastUpdateId(owner, repo, latestUpdateId);
                return !currentLastUpdateId.equals(-1L);
            }

            return false;

        } catch (HttpClientErrorException e) {
            log.error("Ошибка при проверке изменений GitHub API: {}/{}", owner, repo);
            return false;
        } catch (Exception e) {
            log.error("Неожиданный ответ от GitHub API: {}", e.getMessage());
            return false;
        }
    }
}
