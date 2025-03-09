package backend.academy.bot.repository;

public interface SessionRepository {
    TrackSession getSession(Long chatId);

    void updateSession(Long chatId, TrackSession session);

    void clearSession(Long chatId);
}
