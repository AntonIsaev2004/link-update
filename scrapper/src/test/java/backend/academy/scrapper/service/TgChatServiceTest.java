package backend.academy.scrapper.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import backend.academy.scrapper.exception.ChatAlreadyExistsException;
import backend.academy.scrapper.exception.ChatNotExistsException;
import backend.academy.scrapper.repository.SetChatRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.*;

public class TgChatServiceTest {

    @Mock
    private SetChatRepository chatRepository;

    @InjectMocks
    private TgChatService tgChatService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("Чат успешно регистрируется")
    void test0001() {
        Long chatId = 123L;
        when(chatRepository.exists(chatId)).thenReturn(false);

        tgChatService.registerChat(chatId);

        verify(chatRepository, times(1)).add(chatId);
    }

    @Test
    @DisplayName("Выбрасывается ошибка при повторной регистрации чата")
    void test0002() {
        Long chatId = 123L;
        when(chatRepository.exists(chatId)).thenReturn(true);

        assertThatThrownBy(() -> tgChatService.registerChat(chatId)).isInstanceOf(ChatAlreadyExistsException.class);

        verify(chatRepository, never()).add(chatId);
    }

    @Test
    @DisplayName("Чат успешно удаляется")
    void test0003() {
        Long chatId = 123L;
        when(chatRepository.exists(chatId)).thenReturn(true);

        tgChatService.deleteChat(chatId);

        verify(chatRepository, times(1)).delete(chatId);
    }

    @Test
    @DisplayName("Выбрасывается ошибка при удалении несуществующего чата")
    void test0004() {
        Long chatId = 123L;
        when(chatRepository.exists(chatId)).thenReturn(false);

        assertThatThrownBy(() -> tgChatService.deleteChat(chatId)).isInstanceOf(ChatNotExistsException.class);

        verify(chatRepository, never()).delete(chatId);
    }
}
