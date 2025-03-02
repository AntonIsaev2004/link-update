package backend.academy.bot.components;

import backend.academy.TestModule;
import backend.academy.bot.dto.LinkResponse;
import backend.academy.bot.exception.ScrapperResponseException;
import backend.academy.bot.repository.BotState;
import backend.academy.bot.repository.MapSessionRepository;
import backend.academy.bot.repository.MapUserStateRepository;
import backend.academy.bot.repository.TrackSession;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.Arrays;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class MessageHandler {
    private final ScrapperClient scrapperClient;
    private final MapUserStateRepository userStates;
    private final MapSessionRepository sessionRepository;


    @Autowired
    public MessageHandler(ScrapperClient scrapperClient, MapUserStateRepository userStates, MapSessionRepository sessionRepository) {
        this.scrapperClient = scrapperClient;
        this.userStates = userStates;
        this.sessionRepository = sessionRepository;
    }

    public SendMessage handleCommand(Update update) {
        String text = update.message().text();
        long chatId = update.message().chat().id();

        try {
            switch (text.split(" ")[0]) {
                case "/start":
                    scrapperClient.registerChat(chatId);
                    return new SendMessage(chatId, "Вы успешно зарегистрированы!");

                case "/help":
                    return new SendMessage(chatId, "Доступные команды:\n" +
                        "/track - добавить ссылку\n" +
                        "/untrack - удалить ссылку\n" +
                        "/list - показать список");

                case "/list":
                    List<LinkResponse> links = scrapperClient.getTrackedLinks(chatId);
                    return new SendMessage(chatId, links.isEmpty() ? "У вас нет отслеживаемых ссылок" : String.join("\n", links.toString())); //разобраться с выводом ссылок

                case "/track":
                    userStates.setUserState(chatId, BotState.WAITING_FOR_TRACK_LINK);
                    return new SendMessage(chatId, "Введите ссылку для отслеживания:");

                case "/untrack":
                    userStates.setUserState(chatId, BotState.WAITING_FOR_UNTRACK_LINK);
                    return new SendMessage(chatId, "Введите ссылку для удаления:");

                default:
                    return new SendMessage(chatId, "Неизвестная команда. Используйте /help.");
            }
        } catch (ScrapperResponseException e) {
            log.error("Ошибка при обработке команды {}: {}", text, e.getMessage());
            return new SendMessage(chatId, e.userDesc());
        } catch (Exception e) {
            return new SendMessage(chatId, "unknown error");
        }
    }

        public SendMessage handleUserMessage(Update update) {
            long chatId = update.message().chat().id();
            String message = update.message().text();
            TrackSession session = sessionRepository.getSession(chatId);

            try {
                switch (userStates.getUserState(chatId)) {
                    case WAITING_FOR_TRACK_LINK:
                        session.link(message);
                        sessionRepository.updateSession(chatId, session);

                        userStates.setUserState(chatId, BotState.WAITING_FOR_TRACK_TAGS);

                        return new SendMessage(chatId, "Введите теги (через пробел, опционально):");

                    case WAITING_FOR_TRACK_TAGS:
                        session.tags(Arrays.asList(message.split("\\s+")));
                        sessionRepository.updateSession(chatId, session);

                        userStates.setUserState(chatId, BotState.WAITING_FOR_TRACK_FILTERS);

                        return new SendMessage(chatId, "Настройте фильтры (опционально):");

                    case WAITING_FOR_TRACK_FILTERS:
                        session.filters(Arrays.asList(message.split("\\s+")));
                        sessionRepository.updateSession(chatId, session);

                        scrapperClient.addTrackedLink(
                            chatId,
                            session.link(),
                            session.tags(),
                            session.filters()
                        );

                        sessionRepository.clearSession(chatId);
                        userStates.removeUserState(chatId);

                        return new SendMessage(chatId, "Ссылка успешно добавлена!");

                    case WAITING_FOR_UNTRACK_LINK:
                        scrapperClient.removeTrackedLink(chatId, message);
                        userStates.removeUserState(chatId);
                        return new SendMessage(chatId, "Ссылка удалена!");

                    default:
                        return new SendMessage(chatId, "Я вас не понял. Используйте /help.");
                }
            } catch (ScrapperResponseException e) {
                String text = update.message().text();
                log.error("Ошибка при обработке команды {}: {}", text, e.getMessage());
                return new SendMessage(chatId, e.userDesc());
            } catch (Exception e) {
                return new SendMessage(chatId, "unknown error");
            }
        }
    }

