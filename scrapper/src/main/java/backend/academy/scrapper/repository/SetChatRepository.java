package backend.academy.scrapper.repository;

import java.util.HashSet;
import java.util.Set;
import org.springframework.stereotype.Repository;

@Repository
public class SetChatRepository implements ChatRepository {
    private final Set<Long> chats = new HashSet<>();

    @Override
    public boolean exists(Long chatId) {
        return chats.contains(chatId);
    }

    @Override
    public void add(Long chatId) {
        chats.add(chatId);
    }

    @Override
    public void delete(Long chatId) {
        chats.remove(chatId);
    }
}
