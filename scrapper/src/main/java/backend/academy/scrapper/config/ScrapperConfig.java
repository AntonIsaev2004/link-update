package backend.academy.scrapper.config;

import jakarta.annotation.PostConstruct;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app", ignoreUnknownFields = false)
public record ScrapperConfig(GithubCredentials github, StackOverflowCredentials stackOverflow) {
    public record GithubCredentials(@NotEmpty String token, @NotEmpty String url) {}
    public record StackOverflowCredentials(@NotEmpty String key, @NotEmpty String accessToken, @NotEmpty String url) {}
}
