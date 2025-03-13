package backend.academy.scrapper.components;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class LinkValidator {
    private static final Pattern STACKOVERFLOW_PATTERN =
            Pattern.compile("^https://stackoverflow\\.com/questions/([0-9]+)(?:/\\S*)?$");
    private static final Pattern GITHUB_PATTERN = Pattern.compile("^https://github\\.com/([^/]+)/([^/]+)(?:/.*)?$");
    private final GitHubClient gitHubClient;

    public boolean isValidStackOverflowUrl(String url) {
        return STACKOVERFLOW_PATTERN.matcher(url).matches();
    }

    public boolean isValidGitHubUrl(String url) {
        log.info("Валидация ссылки гитхаб: {}", url);
        return GITHUB_PATTERN.matcher(url).matches();
    }

    public boolean isValidUrl(String url) {
        return isValidStackOverflowUrl(url) || isValidGitHubUrl(url);
    }

    public String normalizeStackOverflowUrl(String url) {
        Matcher matcher = STACKOVERFLOW_PATTERN.matcher(url);
        if (matcher.matches()) {
            return "https://stackoverflow.com/questions/" + matcher.group(1);
        }
        throw new IllegalArgumentException("Некорректная ссылка StackOverflow: " + url);
    }

    public boolean isExistingGitHubRepo(String url) {
        Matcher matcher = GITHUB_PATTERN.matcher(url);
        if (!matcher.matches()) {
            return false;
        }
        log.info("Проверка существования репозитория гитхаб: {}", url);
        return gitHubClient.repoExists(matcher.group(1), matcher.group(2));
    }
}
