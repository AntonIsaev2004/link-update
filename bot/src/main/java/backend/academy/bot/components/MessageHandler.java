package backend.academy.bot.components;

import backend.academy.bot.config.MessageConfig;
import backend.academy.bot.exception.ScrapperResponseException;
import backend.academy.bot.repository.BotState;
import backend.academy.bot.repository.MapSessionRepository;
import backend.academy.bot.repository.MapUserStateRepository;
import backend.academy.bot.repository.TrackSession;
import backend.academy.dto.ListLinksResponse;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class MessageHandler {
    private final ScrapperClient scrapperClient;
    private final MapUserStateRepository userStates;
    private final MapSessionRepository sessionRepository;
    private final MessageConfig messageConfig;

    @Autowired
    public MessageHandler(
            ScrapperClient scrapperClient,
            MapUserStateRepository userStates,
            MapSessionRepository sessionRepository,
            MessageConfig messageConfig) {
        this.scrapperClient = scrapperClient;
        this.userStates = userStates;
        this.sessionRepository = sessionRepository;
        this.messageConfig = messageConfig;
    }

    public SendMessage handleCommand(Update update) {
        String text = update.message().text();
        long chatId = update.message().chat().id();

        try {
            return switch (text.split(" ", 1)[0]) {
                case "/start" -> {
                    scrapperClient.registerChat(chatId);
                    yield new SendMessage(chatId, messageConfig.successRegister());
                }
                case "/help" -> new SendMessage(chatId, messageConfig.helpCommand());
                case "/list" -> {
                    ListLinksResponse links = scrapperClient.getTrackedLinks(chatId);
                    yield new SendMessage(
                            chatId,
                            links.size() == 0 ? messageConfig.noTrackedLinks() : String.join("\n", formatLinks(links)));
                }
                case "/track" -> {
                    userStates.setUserState(chatId, BotState.WAITING_FOR_TRACK_LINK);
                    yield new SendMessage(chatId, messageConfig.trackCommand());
                }
                case "/untrack" -> {
                    userStates.setUserState(chatId, BotState.WAITING_FOR_UNTRACK_LINK);
                    yield new SendMessage(chatId, messageConfig.untrackCommand());
                }
                default -> new SendMessage(chatId, messageConfig.unknownCommand());
            };
        } catch (ScrapperResponseException e) {
            log.error("Ошибка при обработке команды {}: {}", text, e.getMessage());
            return new SendMessage(chatId, e.userDesc());
        } catch (Exception e) {
            return new SendMessage(chatId, messageConfig.unknownError());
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

                    return new SendMessage(chatId, messageConfig.printTags());

                case WAITING_FOR_TRACK_TAGS:
                    session.tags(Arrays.asList(message.split("\\s+")));
                    sessionRepository.updateSession(chatId, session);

                    userStates.setUserState(chatId, BotState.WAITING_FOR_TRACK_FILTERS);

                    return new SendMessage(chatId, messageConfig.printFilters());

                case WAITING_FOR_TRACK_FILTERS:
                    session.filters(Arrays.asList(message.split("\\s+")));
                    sessionRepository.updateSession(chatId, session);

                    scrapperClient.addTrackedLink(chatId, session.link(), session.tags(), session.filters());

                    sessionRepository.clearSession(chatId);
                    userStates.removeUserState(chatId);

                    return new SendMessage(chatId, messageConfig.successAddLink());

                case WAITING_FOR_UNTRACK_LINK:
                    scrapperClient.removeTrackedLink(chatId, message);
                    userStates.removeUserState(chatId);
                    return new SendMessage(chatId, messageConfig.successDeleteLink());

                default:
                    return new SendMessage(chatId, messageConfig.unknownMessage());
            }
        } catch (ScrapperResponseException e) {
            String text = update.message().text();
            log.error("Ошибка при обработке сообщения {}: {}", text, e.getMessage());
            return new SendMessage(chatId, e.userDesc());
        } catch (Exception e) {
            return new SendMessage(chatId, messageConfig.unknownError());
        }
    }

    private List<String> formatLinks(ListLinksResponse listLinksResponse) {

        return listLinksResponse.links().stream()
                .map(link -> String.format(
                        messageConfig.formatLink(),
                        link.url(),
                        link.tags().isEmpty()
                                ? messageConfig.no()
                                : String.join(messageConfig.commaWithSpace(), link.tags()),
                        link.filters().isEmpty()
                                ? messageConfig.no()
                                : String.join(messageConfig.commaWithSpace(), link.filters())))
                .collect(Collectors.toList());
    }
}
