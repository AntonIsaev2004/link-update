package backend.academy.bot.components;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import backend.academy.bot.exception.ScrapperResponseException;
import backend.academy.dto.LinkResponse;
import backend.academy.dto.ListLinksResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import java.util.List;
import org.junit.jupiter.api.*;
import org.springframework.web.client.RestClient;

@WireMockTest(httpPort = 8081)
public class ScrapperClientTest {

    private ScrapperClient scrapperClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        scrapperClient = new ScrapperClient(RestClient.builder(), "http://localhost:8081", objectMapper);
    }

    @Test
    @DisplayName("Проверка успешной регистрации чата")
    void test0001() {
        stubFor(post(urlEqualTo("/tg-chat/123")).willReturn(aResponse().withStatus(200)));

        scrapperClient.registerChat(123L);

        verify(postRequestedFor(urlEqualTo("/tg-chat/123")));
    }

    @Test
    @DisplayName("Обработка ошибки при регистрации чата")
    void test0002() {
        stubFor(post(urlEqualTo("/tg-chat/123"))
                .willReturn(aResponse()
                        .withStatus(404)
                        .withBody("{\"description\": \"Чат уже существует\"}")
                        .withHeader("Content-Type", "application/json")));

        ScrapperResponseException exception =
                assertThrows(ScrapperResponseException.class, () -> scrapperClient.registerChat(123L));
        assertThat(exception.getMessage()).contains("Чат уже существует");
    }

    @Test
    @DisplayName("Получение списка отслеживаемых ссылок")
    void test0003() throws Exception {
        ListLinksResponse expectedResponse = new ListLinksResponse(
                List.of(new LinkResponse(1L, "https://example.com", List.of("tag1"), List.of("filter1"))), 1);
        stubFor(get(urlEqualTo("/links"))
                .withHeader("Tg-Chat-Id", equalTo("123"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody(objectMapper.writeValueAsString(expectedResponse))
                        .withHeader("Content-Type", "application/json")));

        ListLinksResponse actualResponse = scrapperClient.getTrackedLinks(123L);

        assertThat(actualResponse).isEqualTo(expectedResponse);
        verify(getRequestedFor(urlEqualTo("/links")).withHeader("Tg-Chat-Id", equalTo("123")));
    }

    @Test
    @DisplayName("Проверка успешного удаления чата")
    void test0004() {
        stubFor(delete(urlEqualTo("/links"))
                .withHeader("Tg-Chat-Id", equalTo("123"))
                .willReturn(aResponse().withStatus(200)));

        scrapperClient.removeTrackedLink(123L, "https://example.com");

        verify(deleteRequestedFor(urlEqualTo("/links")).withHeader("Tg-Chat-Id", equalTo("123")));
    }

    @Test
    @DisplayName("Обработка ошибки при удалении ссылки")
    void test0005() {
        stubFor(delete(urlEqualTo("/links"))
                .willReturn(aResponse()
                        .withStatus(404)
                        .withBody("{\"description\": \"Вы не отслеживаете данную ссылку\"}")
                        .withHeader("Content-Type", "application/json")));

        ScrapperResponseException exception = assertThrows(
                ScrapperResponseException.class, () -> scrapperClient.removeTrackedLink(123L, "https://example.com"));
        assertThat(exception.getMessage()).contains("Вы не отслеживаете данную ссылку");
    }

    @Test
    @DisplayName("Проверка успешного добавления ссылки")
    void test0006() throws Exception {
        stubFor(post(urlEqualTo("/links"))
                .withHeader("Tg-Chat-Id", equalTo("123"))
                .willReturn(aResponse().withStatus(200)));

        scrapperClient.addTrackedLink(123L, "https://example.com", List.of("tag1"), List.of("filter1"));

        verify(postRequestedFor(urlEqualTo("/links")).withHeader("Tg-Chat-Id", equalTo("123")));
    }

    @Test
    @DisplayName("Обработка ошибки при добавлении ссылки - ссылка уже отслеживается")
    void test0007() {
        stubFor(post(urlEqualTo("/links"))
                .willReturn(aResponse()
                        .withStatus(400)
                        .withBody("{\"description\": \"Ссылка уже отслеживается\"}")
                        .withHeader("Content-Type", "application/json")));

        ScrapperResponseException exception = assertThrows(
                ScrapperResponseException.class,
                () -> scrapperClient.addTrackedLink(123L, "https://example.com", List.of("tag1"), List.of("filter1")));

        assertThat(exception.getMessage()).contains("Ссылка уже отслеживается");
    }

    @Test
    @DisplayName("Обработка ошибки при добавлении ссылки - неподдерживаемый формат ссылки")
    void test0008() {
        stubFor(post(urlEqualTo("/links"))
                .willReturn(aResponse()
                        .withStatus(400)
                        .withBody("{\"description\": \"Неподдерживаемый формат ссылки\"}")
                        .withHeader("Content-Type", "application/json")));

        ScrapperResponseException exception = assertThrows(
                ScrapperResponseException.class,
                () -> scrapperClient.addTrackedLink(123L, "smtp://example.com", List.of("tag1"), List.of("filter1")));

        assertThat(exception.getMessage()).contains("Неподдерживаемый формат ссылки");
    }

    @Test
    @DisplayName("Обработка ошибки при добавлении ссылки - такого репозитория не существует")
    void test0009() {
        stubFor(post(urlEqualTo("/links"))
                .willReturn(aResponse()
                        .withStatus(400)
                        .withBody("{\"description\": \"Такого репозитория не существует\"}")
                        .withHeader("Content-Type", "application/json")));

        ScrapperResponseException exception = assertThrows(
                ScrapperResponseException.class,
                () -> scrapperClient.addTrackedLink(
                        123L, "https://github.com/sber_is_better/repo1", List.of("tag1"), List.of("filter1")));

        assertThat(exception.getMessage()).contains("Такого репозитория не существует");
    }
}
