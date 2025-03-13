package backend.academy.scrapper.repository;

import static org.assertj.core.api.Assertions.*;

import backend.academy.dto.AddLinkRequest;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class MapLinkRepositoryTest {

    private MapLinkRepository mapLinkRepository;

    @BeforeEach
    void setUp() {
        mapLinkRepository = new MapLinkRepository();
    }

    @Test
    @DisplayName("Проверка добавления ссылки, которую ещё никто не отслеживает")
    void testAddNewLink() {
        Long chatId = 1L;
        String url = "https://example.com";
        AddLinkRequest request = new AddLinkRequest(url, List.of("tag1"), List.of("filter1"));

        mapLinkRepository.add(chatId, request);

        assertThat(mapLinkRepository.exists(url, chatId)).isTrue();
        assertThat(mapLinkRepository.getSubscribers(url)).containsExactly(chatId);
    }

    @Test
    @DisplayName("Проверка добавление подписчика к уже отслеживаемой ссылке")
    void testAddSubscriberToExistingLink() {
        Long chatId1 = 1L;
        Long chatId2 = 2L;
        String url = "https://example.com";
        AddLinkRequest request1 = new AddLinkRequest(url, List.of("tag1"), List.of("filter1"));
        AddLinkRequest request2 = new AddLinkRequest(url, List.of("tag2"), List.of("filter2"));

        mapLinkRepository.add(chatId1, request1);

        mapLinkRepository.add(chatId2, request2);

        assertThat(mapLinkRepository.exists(url, chatId1)).isTrue();
        assertThat(mapLinkRepository.exists(url, chatId2)).isTrue();
        assertThat(mapLinkRepository.getSubscribers(url)).containsExactlyInAnyOrder(chatId1, chatId2);
    }

    @Test
    @DisplayName("Проверка существования ссылки")
    void testExists() {
        Long chatId = 1L;
        String url = "https://example.com";
        mapLinkRepository.add(chatId, new AddLinkRequest(url, List.of(), List.of()));

        assertThat(mapLinkRepository.exists(url, chatId)).isTrue();
        assertThat(mapLinkRepository.exists("https://not-exists.com", chatId)).isFalse();
    }

    @Test
    @DisplayName("Удаление ссылки для конкретного чата")
    void testDeleteChatFromLink() {
        Long chatId = 1L;
        String url = "https://example.com";
        mapLinkRepository.add(chatId, new AddLinkRequest(url, List.of(), List.of()));

        mapLinkRepository.deleteChat(url, chatId);

        assertThat(mapLinkRepository.exists(url, chatId)).isFalse();
    }

    @Test
    @DisplayName("Получение всех отслеживаемых ссылок")
    void testGetLinks() {
        mapLinkRepository.add(1L, new AddLinkRequest("https://example1.com", List.of(), List.of()));
        mapLinkRepository.add(2L, new AddLinkRequest("https://example2.com", List.of(), List.of()));

        List<String> links = mapLinkRepository.getLinks();

        assertThat(links).containsExactlyInAnyOrder("https://example1.com", "https://example2.com");
    }

    @Test
    @DisplayName("Получение подписчиков ссылки")
    void testGetSubscribers() {
        String url = "https://example.com";
        mapLinkRepository.add(1L, new AddLinkRequest(url, List.of(), List.of()));
        mapLinkRepository.add(2L, new AddLinkRequest(url, List.of(), List.of()));

        List<Long> subscribers = mapLinkRepository.getSubscribers(url);

        assertThat(subscribers).containsExactlyInAnyOrder(1L, 2L);
    }

    @Test
    @DisplayName("Получение данных о ссылке")
    void testGetLinkData() {
        // Arrange
        Long chatId = 1L;
        String url = "https://example.com";
        AddLinkRequest request = new AddLinkRequest(url, List.of("tag1", "tag2"), List.of("filter1"));
        mapLinkRepository.add(chatId, request);

        // Act
        LinkData linkData = mapLinkRepository.getLinkData(url, chatId);

        // Assert
        assertThat(linkData).isNotNull();
        assertThat(linkData.tags()).containsExactly("tag1", "tag2");
        assertThat(linkData.filters()).containsExactly("filter1");
    }
}
