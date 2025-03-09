package backend.academy.bot.repository;

import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Repository;

@Repository
public class MapUserStateRepository implements UserStateRepository {
    private final Map<Long, BotState> userStates = new HashMap<>();

    @Override
    public void setUserState(Long chatId, BotState state) {
        userStates.put(chatId, state);
    }

    @Override
    public BotState getUserState(Long chatId) {
        return userStates.getOrDefault(chatId, BotState.DEFAULT);
    }

    @Override
    public void removeUserState(Long chatId) {
        userStates.remove(chatId);
    }
}
