package backend.academy.scrapper.repository;

import backend.academy.dto.AddLinkRequest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Repository;

@Repository
public class MapLinkRepository implements LinkRepository {
    private final Map<String, Map<Long, LinkData>> links = new HashMap<>();

    @Override
    public boolean exists(String url, Long chatId) {
        return links.containsKey(url) && links.get(url).containsKey(chatId);
    }

    @Override
    public void add(Long chatId, AddLinkRequest request) {
        links.computeIfAbsent(request.link(), k -> new HashMap<>())
                .putIfAbsent(chatId, new LinkData(request.tags(), request.filters()));
    }

    @Override
    public void deleteChat(String url, Long chatId) {
        links.get(url).remove(chatId);
        if (links.get(url).isEmpty()) {
            links.remove(url);
        }
    }

    @Override
    public void deleteLink(String url) {
        links.remove(url);
    }

    @Override
    public List<String> getLinks() {
        return new ArrayList<>(links.keySet());
    }

    public List<String> getTrackedLinksByChat(Long chatId) {
        List<String> result = new ArrayList<>();
        for (var entry : links.entrySet()) {
            if (entry.getValue().containsKey(chatId)) {
                result.add(entry.getKey());
            }
        }
        return result;
    }

    public LinkData getLinkData(String url, Long chatId) {
        return links.getOrDefault(url, Collections.emptyMap()).get(chatId);
    }

    public List<Long> getSubscribers(String url) {
        return new ArrayList<>(links.get(url).keySet());
    }
}
