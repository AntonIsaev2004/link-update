package backend.academy.scrapper.repository;

import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;

@Repository
public class SOUpdateRepository {
    private final Map<Long, Long> lastAnswerIds = new HashMap<>();
    private final Map<Long, Long> lastCommentIds = new HashMap<>();

    public Long getLastAnswerId(Long questionId) {
        return lastAnswerIds.getOrDefault(questionId, -1L);
    }

    public Long getLastCommentId(Long questionId) {
        return lastCommentIds.getOrDefault(questionId, -1L);
    }

    public void updateLastAnswerId(Long questionId, Long answerId) {
        lastAnswerIds.put(questionId, answerId);
    }

    public void updateLastCommentId(Long questionId, Long commentId) {
        lastCommentIds.put(questionId, commentId);
    }
}

