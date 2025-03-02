package backend.academy.scrapper.repository;

import org.springframework.stereotype.Repository;

import java.util.HashSet;
import java.util.Set;

@Repository
public class SetChatRepository implements ChatRepository{
    private final Set<Long> chats = new HashSet<>();

    public boolean exists(Long chatId) {
        return chats.contains(chatId);
    }

    public void add(Long chatId) {
        chats.add(chatId);
    }

    public void delete(Long chatId) {
        chats.remove(chatId);
    }
}
