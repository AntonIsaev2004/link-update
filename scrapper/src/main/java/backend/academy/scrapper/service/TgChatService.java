package backend.academy.scrapper.service;

import backend.academy.scrapper.exception.ChatAlreadyExistsException;
import backend.academy.scrapper.exception.ChatNotExistsException;
import backend.academy.scrapper.repository.SetChatRepository;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
@SuppressFBWarnings({"CRLF_INJECTION_LOGS"})
public class TgChatService {
    private final SetChatRepository chatRepository;

    public void registerChat(Long chatId) {
        if (chatRepository.exists(chatId)) {
            throw new ChatAlreadyExistsException();
        }
        chatRepository.add(chatId);
        log.info("Чат {} зарегистрирован", chatId);
    }

    public void deleteChat(Long chatId) {
        if (!chatRepository.exists(chatId)) {
            throw new ChatNotExistsException();
        }
        chatRepository.delete(chatId);
        log.info("Чат {} удален", chatId);
    }
}
