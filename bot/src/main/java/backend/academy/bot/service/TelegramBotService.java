package backend.academy.bot.service;

import backend.academy.bot.components.MessageHandler;
import backend.academy.bot.config.BotConfig;
import backend.academy.bot.config.MessageConfig;
import backend.academy.dto.LinkUpdate;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.model.botcommandscope.BotCommandScopeDefault;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.request.SetMyCommands;
import jakarta.annotation.PostConstruct;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class TelegramBotService {
    private final TelegramBot bot;
    private final MessageHandler handler;
    private final MessageConfig messageConfig;

    @Autowired
    public TelegramBotService(BotConfig botConfig, MessageHandler handler, MessageConfig messageConfig) {
        this.bot = botConfig.telegramBot();
        this.handler = handler;
        this.messageConfig = messageConfig;
        bot.setUpdatesListener(updates -> {
            updates.forEach(this::onUpdateReceived);
            return UpdatesListener.CONFIRMED_UPDATES_ALL;
        });
    }

    @PostConstruct
    public void registerCommands() {
        List<BotCommand> commands = List.of(
                new BotCommand("/start", "Регистрация пользователя"),
                new BotCommand("/help", "Список доступных команд"),
                new BotCommand("/track", "Начать отслеживание ссылки"),
                new BotCommand("/untrack", "Прекратить отслеживание ссылки"),
                new BotCommand("/list", "Показать список отслеживаемых ссылок"));

        bot.execute(new SetMyCommands(commands.toArray(new BotCommand[0])).scope(new BotCommandScopeDefault()));

        log.info("Команды Telegram-бота зарегистрированы");
    }

    public void onUpdateReceived(Update update) {
        if (update.message() != null && update.message().text() != null) {
            if (update.message().text().startsWith("/")) {
                sendMessage(handler.handleCommand(update));
            } else {
                sendMessage(handler.handleUserMessage(update));
            }
        }
    }

    public void sendUpdates(LinkUpdate linkUpdate) {
        for (Long chatId : linkUpdate.tgChatIds()) {
            SendMessage message = new SendMessage(
                    chatId, messageConfig.updatesViaLink() + linkUpdate.url() + "\n\n" + linkUpdate.description());

            try {
                bot.execute(message);
            } catch (Exception e) {
                log.error("Ошибка отправки сообщения пользователю {}: {}", chatId, e.getMessage());
            }
        }
    }

    private void sendMessage(SendMessage sendMessage) {
        try {
            var response = bot.execute(sendMessage);
            if (!response.isOk()) {
                System.out.println(response.description());
            }
        } catch (Exception e) {
            log.error("Ошибка: метод getEx в ScrapperClient");
        }
    }
}
