package backend.academy.bot.repository;

public interface UserStateRepository {
    void setUserState(Long chatId, BotState state);

    BotState getUserState(Long chatId);

    void removeUserState(Long chatId);
}
