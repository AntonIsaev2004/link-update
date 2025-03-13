package backend.academy.bot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "messages", ignoreUnknownFields = false)
public record MessageConfig(
        String successRegister,
        String noTrackedLinks,
        String helpCommand,
        String trackCommand,
        String untrackCommand,
        String unknownCommand,
        String unknownError,
        String unknownMessage,
        String printTags,
        String printFilters,
        String successAddLink,
        String successDeleteLink,
        String formatLink,
        String no,
        String commaWithSpace,
        String updatesViaLink) {}
