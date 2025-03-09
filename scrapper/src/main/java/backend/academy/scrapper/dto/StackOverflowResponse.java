package backend.academy.scrapper.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class StackOverflowResponse {
    @JsonProperty("items")
    private List<StackOverflowItem> items;

    @Getter
    @AllArgsConstructor
    @NoArgsConstructor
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
