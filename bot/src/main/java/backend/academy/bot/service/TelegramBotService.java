package backend.academy.bot.service;

import backend.academy.bot.components.MessageHandler;
import backend.academy.bot.config.BotConfig;
import backend.academy.bot.dto.LinkUpdate;
import backend.academy.bot.dto.ListLinksResponse;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
@Slf4j
public class TelegramBotService {
    private final TelegramBot bot;
    private final MessageHandler handler;

    @Autowired
    public TelegramBotService(BotConfig botConfig, MessageHandler handler) {
        this.bot = botConfig.telegramBot();
        this.handler = handler;
        bot.setUpdatesListener(updates -> {
            updates.forEach(this::onUpdateReceived);
            return UpdatesListener.CONFIRMED_UPDATES_ALL;
            }
        );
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
            SendMessage message = new SendMessage(chatId,
                "🔔 Обновление по ссылке: " + linkUpdate.url() + "\n\n" + linkUpdate.description());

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
            log.error(e.getMessage());
        }
    }
}
