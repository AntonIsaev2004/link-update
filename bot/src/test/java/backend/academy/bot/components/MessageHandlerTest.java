package backend.academy.bot.components;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.bot.config.MessageConfig;
import backend.academy.bot.repository.BotState;
import backend.academy.bot.repository.MapSessionRepository;
import backend.academy.bot.repository.MapUserStateRepository;
import backend.academy.bot.repository.TrackSession;
import backend.academy.dto.ListLinksResponse;
import com.pengrad.telegrambot.model.Chat;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class MessageHandlerTest {

    @Mock
    private ScrapperClient scrapperClient;

    @Mock
    private MapUserStateRepository userStates;

    @Mock
    private MapSessionRepository sessionRepository;

    @Mock
    private MessageConfig messageConfig;

    @InjectMocks
    private MessageHandler messageHandler;

    private Update createUpdate(String text, long chatId) {
        Update update = mock(Update.class);
        Message message = mock(Message.class);
        Chat chat = mock(Chat.class);
        when(chat.id()).thenReturn(chatId);
        when(message.chat()).thenReturn(chat);
        when(message.text()).thenReturn(text);
        when(update.message()).thenReturn(message);
        return update;
    }

    // Предположим, что SendMessage предоставляет метод getParameters(), возвращающий Map<String, Object>
    // Для целей теста мы будем эмулировать этот момент с помощью метода toString() или аналогичного подхода.

    @Test
    @DisplayName("Проверка корректности работы команды /start")
    public void test0001() {
        long chatId = 123L;
        Update update = createUpdate("/start", chatId);
        when(messageConfig.successRegister()).thenReturn("Вы успешно зарегистрированы!");

        SendMessage result = messageHandler.handleCommand(update);

        assertThat(result.getParameters().get("text")).isEqualTo("Вы успешно зарегистрированы!");
        verify(scrapperClient, times(1)).registerChat(chatId);
    }

    @Test
    @DisplayName("Проверка корректности работы команды /help")
    public void test0002() {
        long chatId = 123L;
        Update update = createUpdate("/help", chatId);
        String expected =
                "Доступные команды:\n/track - добавить ссылку\n/untrack - удалить ссылку\n/list - показать список";
        when(messageConfig.helpCommand()).thenReturn(expected);

        SendMessage result = messageHandler.handleCommand(update);

        assertThat(result.getParameters().get("text")).isEqualTo(expected);
    }

    @Test
    @DisplayName("Проверка корректности работы команды /list при отсутствии отслеживаемых ссылок")
    public void test0003() {
        long chatId = 123L;
        Update update = createUpdate("/list", chatId);
        when(messageConfig.noTrackedLinks()).thenReturn("У вас нет отслеживаемых ссылок");
        ListLinksResponse response = new ListLinksResponse(Collections.emptyList(), 0);
        when(scrapperClient.getTrackedLinks(chatId)).thenReturn(response);

        SendMessage result = messageHandler.handleCommand(update);

        assertThat(result.getParameters().get("text")).isEqualTo("У вас нет отслеживаемых ссылок");
    }

    @Test
    @DisplayName("Проверка ввода неизвестной команды")
    public void test0004() {
        long chatId = 123L;
        Update update = createUpdate("/unknown", chatId);
        when(messageConfig.unknownCommand()).thenReturn("Неизвестная команда. Используйте /help.");

        SendMessage result = messageHandler.handleCommand(update);

        assertThat(result.getParameters().get("text")).isEqualTo("Неизвестная команда. Используйте /help.");
    }

    @Test
    @DisplayName("Проверка команды /track: ввод ссылки, тегов и фильтров")
    public void test0005() {
        long chatId = 123L;
        String linkInput = "https://stackoverflow.com/questions/12345678";
        Update updateLink = createUpdate(linkInput, chatId);
        when(userStates.getUserState(chatId)).thenReturn(BotState.WAITING_FOR_TRACK_LINK);
        TrackSession session = new TrackSession();

        when(sessionRepository.getSession(chatId)).thenReturn(session);
        when(messageConfig.printTags()).thenReturn("Введите теги (через пробел, опционально):");

        SendMessage resultLink = messageHandler.handleUserMessage(updateLink);

        assertThat(resultLink.getParameters().get("text")).isEqualTo("Введите теги (через пробел, опционально):");
        verify(sessionRepository, times(1)).updateSession(chatId, session);
        verify(userStates, times(1)).setUserState(chatId, BotState.WAITING_FOR_TRACK_TAGS);
        assertThat(session.link()).isEqualTo(linkInput);

        String tagsInput = "java spring";
        Update updateTags = createUpdate(tagsInput, chatId);
        when(userStates.getUserState(chatId)).thenReturn(BotState.WAITING_FOR_TRACK_TAGS);
        when(messageConfig.printFilters()).thenReturn("Настройте фильтры (опционально):");

        SendMessage resultTags = messageHandler.handleUserMessage(updateTags);

        assertThat(resultTags.getParameters().get("text")).isEqualTo("Настройте фильтры (опционально):");
        verify(sessionRepository, times(2)).updateSession(chatId, session);
        verify(userStates, times(1)).setUserState(chatId, BotState.WAITING_FOR_TRACK_FILTERS);

        assertThat(session.tags()).isEqualTo(Arrays.asList("java", "spring"));

        String filtersInput = "comments answers";
        Update updateFilters = createUpdate(filtersInput, chatId);
        when(userStates.getUserState(chatId)).thenReturn(BotState.WAITING_FOR_TRACK_FILTERS);
        when(messageConfig.successAddLink()).thenReturn("Ссылка успешно добавлена!");

        SendMessage resultFilters = messageHandler.handleUserMessage(updateFilters);

        assertThat(resultFilters.getParameters().get("text")).isEqualTo("Ссылка успешно добавлена!");
        verify(scrapperClient, times(1)).addTrackedLink(chatId, session.link(), session.tags(), session.filters());
        verify(sessionRepository, times(1)).clearSession(chatId);
        verify(userStates, times(1)).removeUserState(chatId);
        assertThat(session.filters()).isEqualTo(Arrays.asList("comments", "answers"));
    }
}
