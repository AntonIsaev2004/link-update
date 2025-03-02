package backend.academy.bot.repository;

import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;

@Repository
public class MapSessionRepository implements SessionRepository {
    private final Map<Long, TrackSession> sessions = new HashMap<>();

    public TrackSession getSession(Long chatId) {
        return sessions.getOrDefault(chatId, new TrackSession());
    }

    public void updateSession(Long chatId, TrackSession session) {
        sessions.put(chatId, session);
    }

    public void clearSession(Long chatId) {
        sessions.remove(chatId);
    }
}
