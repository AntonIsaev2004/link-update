package backend.academy.scrapper.service;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.dto.LinkUpdate;
import backend.academy.scrapper.components.BotClient;
import backend.academy.scrapper.components.GitHubClient;
import backend.academy.scrapper.components.StackOverflowClient;
import backend.academy.scrapper.repository.MapLinkRepository;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

@WireMockTest(httpPort = 8081)
public class LinkUpdateServiceTest {

    @Mock
    private MapLinkRepository linkRepository;

    @Mock
    private BotClient botClient;

    @Mock
    private GitHubClient gitHubClient;

    @Mock
    private StackOverflowClient stackOverflowClient;

    @InjectMocks
    private LinkUpdateService linkUpdateService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("Проверка корректной проверки обновления по StackOverflow ссылкам")
    void test0001() {
        // Arrange
        String url = "https://stackoverflow.com/questions/9999999999";
        when(linkRepository.getLinks()).thenReturn(List.of(url));
        when(linkRepository.getSubscribers(url)).thenReturn(List.of(1L, 2L));
        when(stackOverflowClient.checkForUpdates(9999999999L)).thenReturn(true);

        // Act
        linkUpdateService.checkForUpdates();

        // Assert
        verify(botClient, times(1)).sendUpdate(any(LinkUpdate.class));
    }

    @Test
    @DisplayName("Проверка корректной проверки обновления по GitHub ссылкам")
    void test0002() {
        String url = "https://github.com/sber_is_better/repo";
        when(linkRepository.getLinks()).thenReturn(List.of(url));
        when(linkRepository.getSubscribers(url)).thenReturn(List.of(1L));
        when(gitHubClient.repoHasChanges("sber_is_better", "repo")).thenReturn(true);

        linkUpdateService.checkForUpdates();

        verify(botClient, times(1)).sendUpdate(any(LinkUpdate.class));
    }

    @Test
    @DisplayName("Проверка, что обновления не отправляются, если нет подписчиков")
    void test0003() {
        String url = "https://github.com/sber_is_better/repo";
        when(linkRepository.getLinks()).thenReturn(List.of(url));
        when(gitHubClient.repoHasChanges("sber_is_better", "repo")).thenReturn(true);
        when(linkRepository.getSubscribers(url)).thenReturn(List.of());

        linkUpdateService.checkForUpdates();

        verify(botClient, never()).sendUpdate(any(LinkUpdate.class));
    }
}
