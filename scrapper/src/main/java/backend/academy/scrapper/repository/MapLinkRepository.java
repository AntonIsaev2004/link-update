package backend.academy.scrapper.repository;

import backend.academy.scrapper.dto.AddLinkRequest;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class MapLinkRepository implements LinkRepository {
    private final Map<String, Map<Long, LinkData>> links = new HashMap<>();

    public boolean exists(String url, Long chatId) {
        return links.containsKey(url) && links.get(url).containsKey(chatId);
    }

    public void add(Long chatId, AddLinkRequest request) {
        links.computeIfAbsent(request.link(), k -> new HashMap<>())
            .putIfAbsent(chatId, new LinkData(request.tags(), request.filters()));
    }

    public void deleteChat(String url, Long chatId) {
        links.get(url).remove(chatId);
        if (links.get(url).isEmpty()) {
            links.remove(url);
        }
    }
    public void deleteLink(String url) {
        links.remove(url);
    }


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
