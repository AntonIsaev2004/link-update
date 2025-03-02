package backend.academy.scrapper.components;

import backend.academy.scrapper.config.ScrapperConfig;
import backend.academy.scrapper.exception.TMPException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
public class GitHubClient {
    private final RestClient restClient;
    private final ScrapperConfig config;

    @Autowired
    public GitHubClient(RestClient.Builder builder, ScrapperConfig config) {
        this.restClient = builder.baseUrl(config.github().url()).build();
        this.config = config;
    }

    public boolean repoExists(String owner, String repo) {
        try {
            restClient.get()
                .uri("/repos/{owner}/{repo}", owner, repo)
                .retrieve()
                .toBodilessEntity();
            return true;
        } catch (HttpClientErrorException.NotFound e) {
            return false;
        } catch (HttpClientErrorException e) {
            log.error("Ошибка при обращении к GitHub API: {}/{}", owner, repo);
            throw new TMPException();
        }
    }

    public boolean repoHasChanges(String owner, String repo) {
        try {
            var response = restClient.get()
                .uri("/repos/{owner}/{repo}/events", owner, repo)
                .retrieve()
                .body(String.class);

            return response != null && !response.isEmpty();
        } catch (HttpClientErrorException e) {
            log.error("Ошибка при проверке изменений GitHub API: {}/{}", owner, repo);
            throw new TMPException();
        }
    }
}
