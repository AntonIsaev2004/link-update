package backend.academy.bot.config;

import com.pengrad.telegrambot.TelegramBot;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;


@Getter
@Validated
@ConfigurationProperties(prefix = "app")
public class BotConfig {
    private String telegramToken;

    public TelegramBot telegramBot() {
        return new TelegramBot(telegramToken);
    }

    public void setTelegramToken(String telegramToken) {
        this.telegramToken = telegramToken;
    }
}
