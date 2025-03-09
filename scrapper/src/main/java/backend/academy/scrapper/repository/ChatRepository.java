package backend.academy.scrapper.repository;

public interface ChatRepository {
    boolean exists(Long chatId);

    void add(Long chatId);

    void delete(Long chatId);
}
