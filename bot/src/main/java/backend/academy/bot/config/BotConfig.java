package backend.academy.bot.config;

import com.pengrad.telegrambot.TelegramBot;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

// @Setter
// @Getter
// @Validated
// @ConfigurationProperties(prefix = "app", ignoreUnknownFields = false)
// public class BotConfig {
//    private String telegramToken;
//
//    public TelegramBot telegramBot() {
//        System.out.println("token: " + telegramToken);
//        return new TelegramBot(telegramToken);
//    }
// }

@Validated
@ConfigurationProperties(prefix = "app")
public record BotConfig(String telegramToken) {
    public TelegramBot telegramBot() {
        return new TelegramBot(telegramToken);
    }
}
