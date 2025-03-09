package backend.academy.scrapper.components;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class LinkValidatorTest {

    @Mock
    private GitHubClient gitHubClient;

    @InjectMocks
    private LinkValidator linkValidator;

    @Test
    @DisplayName("Проверка корректной валидации StackOverflow URL")
    void test0001() {
        assertThat(linkValidator.isValidStackOverflowUrl("https://stackoverflow.com/questions/12345678"))
                .isTrue();
        assertThat(linkValidator.isValidStackOverflowUrl("https://stackoverflow.com/questions/98765432/some-title"))
                .isTrue();
        assertThat(linkValidator.isValidStackOverflowUrl("https://stackoverflow.com/q/12345678"))
                .isFalse();
    }

    @Test
    @DisplayName("Проверка корректной валидации GitHub URL")
    void test0002() {
        assertThat(linkValidator.isValidGitHubUrl("https://github.com/user/repo"))
                .isTrue();
        assertThat(linkValidator.isValidGitHubUrl("https://github.com/user/repo/issues"))
                .isTrue();
        assertThat(linkValidator.isValidGitHubUrl("https://github.com/user")).isFalse();
    }

    @Test
    @DisplayName("Проверка нормализации StackOverflow URL")
    void test0003() {
        assertThat(linkValidator.normalizeStackOverflowUrl("https://stackoverflow.com/questions/12345678/title"))
                .isEqualTo("https://stackoverflow.com/questions/12345678");
    }

    @Test
    @DisplayName("Проверка существования GitHub репозитория")
    void test0004() {
        String url = "https://github.com/user/repo";
        when(gitHubClient.repoExists("user", "repo")).thenReturn(true);

        assertThat(linkValidator.isExistingGitHubRepo(url)).isTrue();
    }
}
