package backend.academy.scrapper.repository;

import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Repository;

@Repository
public class GitHubUpdateRepository {
    private final Map<String, Long> lastUpdateIds = new HashMap<>();

    public Long getLastUpdateId(String owner, String repo) {
        return lastUpdateIds.getOrDefault(owner + "/" + repo, -1L);
    }

    public void updateLastUpdateId(String owner, String repo, Long newId) {
        lastUpdateIds.put(owner + "/" + repo, newId);
    }
}
