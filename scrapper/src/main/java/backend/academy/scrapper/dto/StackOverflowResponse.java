package backend.academy.scrapper.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import java.util.List;

@Getter
public class StackOverflowResponse {
    @JsonProperty("items")
    private List<StackOverflowItem> items;

    @Getter
    public static class StackOverflowItem {
        @JsonProperty("answer_id")
        private Long answerId;

        @JsonProperty("comment_id")
        private Long commentId;
    }

    public Long getLatestAnswerId() {
        return items != null && !items.isEmpty() ? items.getFirst().answerId() : -1L;
    }

    public Long getLatestCommentId() {
        return items != null && !items.isEmpty() ? items.getFirst().commentId() : -1L;
    }
}
