package backend.academy.bot.repository;

import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Repository;

@Repository
public class MapSessionRepository implements SessionRepository {
    private final Map<Long, TrackSession> sessions = new HashMap<>();

    @Override
    public TrackSession getSession(Long chatId) {
        return sessions.getOrDefault(chatId, new TrackSession());
    }

    @Override
    public void updateSession(Long chatId, TrackSession session) {
        sessions.put(chatId, session);
    }

    @Override
    public void clearSession(Long chatId) {
        sessions.remove(chatId);
    }
}
