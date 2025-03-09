package backend.academy.scrapper.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import backend.academy.dto.AddLinkRequest;
import backend.academy.dto.ListLinksResponse;
import backend.academy.dto.RemoveLinkRequest;
import backend.academy.scrapper.components.LinkValidator;
import backend.academy.scrapper.exception.*;
import backend.academy.scrapper.repository.MapLinkRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.*;

public class TrackedLinkServiceTest {

    @Mock
    private MapLinkRepository linkRepository;

    @Mock
    private LinkValidator linkValidator;

    @InjectMocks
    private TrackedLinkService trackedLinkService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("Корректное получение списка отслеживаемых ссылок")
    void test0001() {
        Long chatId = 123L;
        when(linkRepository.getTrackedLinksByChat(chatId))
                .thenReturn(List.of("https://example1.com", "https://example2.com"));
        ListLinksResponse response = trackedLinkService.getTrackedLinks(chatId);

        assertThat(response.links()).hasSize(2);
    }

    @Test
    @DisplayName("Добавление новой ссылки")
    void test0002() {
        Long chatId = 123L;
        AddLinkRequest request = new AddLinkRequest("https://example.com", List.of(), List.of());
        when(linkValidator.isValidUrl(request.link())).thenReturn(true);
        when(linkRepository.exists(request.link(), chatId)).thenReturn(false);
        when(linkValidator.isExistingGitHubRepo(request.link())).thenReturn(true);

        trackedLinkService.addTrackedLink(chatId, request);

        verify(linkRepository, times(1)).add(eq(chatId), any(AddLinkRequest.class));
    }

    @Test
    @DisplayName("Ошибка при добавлении уже отслеживаемой ссылки")
    void test0003() {
        Long chatId = 123L;
        AddLinkRequest request = new AddLinkRequest("https://example.com", List.of(), List.of());
        when(linkValidator.isValidUrl(request.link())).thenReturn(true);
        when(linkRepository.exists(request.link(), chatId)).thenReturn(true);
        when(linkValidator.isExistingGitHubRepo(request.link())).thenReturn(true);

        assertThatThrownBy(() -> trackedLinkService.addTrackedLink(chatId, request))
                .isInstanceOf(AlreadyTrackedLinkException.class);
    }

    @Test
    @DisplayName("Ошибка при добавлении ссылки на несуществующий репо GitHub")
    void test0004() {
        Long chatId = 123L;
        AddLinkRequest request = new AddLinkRequest("https://example.com", List.of(), List.of());
        when(linkValidator.isValidUrl(request.link())).thenReturn(true);
        when(linkRepository.exists(request.link(), chatId)).thenReturn(false);
        when(linkValidator.isExistingGitHubRepo(request.link())).thenReturn(false);

        assertThatThrownBy(() -> trackedLinkService.addTrackedLink(chatId, request))
                .isInstanceOf(RepoNotFoundException.class);
    }

    @Test
    @DisplayName("Проверка корректного удаления ссылки")
    void test0005() {
        Long chatId = 123L;
        RemoveLinkRequest request = new RemoveLinkRequest("https://example.com");
        when(linkRepository.exists(request.link(), chatId)).thenReturn(true);

        trackedLinkService.removeTrackedLink(chatId, request);

        verify(linkRepository, times(1)).deleteChat(request.link(), chatId);
    }
}
