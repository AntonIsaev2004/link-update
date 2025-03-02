package backend.academy.scrapper.components;

import backend.academy.scrapper.config.ScrapperConfig;
import backend.academy.scrapper.dto.StackOverflowResponse;
import backend.academy.scrapper.repository.SOUpdateRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import java.util.List;

@Component
@Slf4j
public class StackOverflowClient {
    private final RestClient restClient;
    private final String apiKey;
    private final String accessToken;
    private final SOUpdateRepository updateRepository;


    @Autowired
    public StackOverflowClient(RestClient.Builder builder, ScrapperConfig config, SOUpdateRepository updateRepository) {
        this.updateRepository = updateRepository;
        this.restClient = builder.baseUrl(config.stackOverflow().url())
            .defaultHeaders(headers -> headers.set(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)).build();
        this.apiKey = config.stackOverflow().key();
        this.accessToken = config.stackOverflow().accessToken();
    }

    public boolean checkForUpdates(Long questionId) {
        try {
            var answerResponse = restClient.get()
                .uri("/questions/{id}/answers?order=desc&sort=creation&site=stackoverflow",
                    questionId
//                    , apiKey, accessToken
                )
                .retrieve()
                .body(StackOverflowResponse.class);
//&key={key}&access_token={token}
            var commentResponse = restClient.get()
                .uri("/questions/{id}/comments?order=desc&sort=creation&site=stackoverflow",
                    questionId
//                    , apiKey, accessToken
                )
                .retrieve()
                .body(StackOverflowResponse.class);

            Long latestAnswerId = answerResponse.getLatestAnswerId();
            Long latestCommentId = commentResponse.getLatestCommentId();

            boolean hasNewAnswer = updateRepository.getLastAnswerId(questionId) < latestAnswerId;
            boolean hasNewComment = updateRepository.getLastCommentId(questionId) < latestCommentId;

            if (hasNewAnswer) {
//                if (updateRepository.getLastAnswerId(questionId).equals(-1L)) {
//                    updateRepository.updateLastAnswerId(questionId, latestAnswerId);
//                    return false;
//                }
                updateRepository.updateLastAnswerId(questionId, latestAnswerId);
                return true;
            }

            if (hasNewComment) {
//                if (updateRepository.getLastCommentId(questionId).equals(-1L)) {
//                    updateRepository.updateLastCommentId(questionId, latestCommentId);
//                    return false;
//                }
                updateRepository.updateLastCommentId(questionId, latestCommentId);
                return true;
            }
            return false;
        } catch (HttpClientErrorException e) {
            log.error("Ошибка запроса StackOverflow API: {}", e.getMessage());
            return false;
        } catch (Exception e) {
            log.error("Неожиданный ответ от StackOverflow API: {}", e.getMessage());
            return false;
        }
    }

//    public StackOverflowResponse checkUpdates(Long questionId) {
////        return restClient.get()
////            .uri("/questions/{id}?order=desc&sort=activity&site=stackoverflow&key={key}&access_token={token}",
////                questionId, apiKey, accessToken)
////            .retrieve()
////            .body(StackOverflowResponse.class);
//        checkAnswers(questionId);
//        checkComments(questionId);
//    }
//
//    private void checkAnswers(Long questionId) {
//        String url = String.format("/questions/%d/answers?order=desc&sort=creation&site=stackoverflow&access_token=%s",
//            questionId, accessToken);
//        StackOverflowAnswerResponse response = restClient.get()
//            .uri(url)
//            .retrieve()
//            .body(StackOverflowAnswerResponse.class);
//
//        if (response != null && response.items != null) {
//            response.items.stream().findFirst().ifPresent(answer -> {
//                long lastStoredId = updateRepository.getLastAnswerId(questionId);
//                if (answer.answerId > lastStoredId) {
//                    updateRepository.updateLastAnswerId(questionId, answer.answerId);
//                    log.info("Новый ответ для вопроса {}: {}", questionId, answer);
//                }
//            });
//        }
//    }
//
//    private void checkComments(Long questionId) {
//        String url = String.format("/questions/%d/comments?order=desc&sort=creation&site=stackoverflow&access_token=%s",
//            questionId, accessToken);
//        StackOverflowCommentResponse response = restClient.get()
//            .uri(url)
//            .retrieve()
//            .body(StackOverflowCommentResponse.class);
//        if (response != null && response.items != null) {
//            response.items.stream().findFirst().ifPresent(comment -> {
//                long lastStoredId = updateRepository.getLastCommentId(questionId);
//                if (comment.commentId > lastStoredId) {
//                    updateRepository.updateLastCommentId(questionId, comment.commentId);
//                    log.info("Новый комментарий для вопроса {}: {}", questionId, comment);
//                }
//            });
//        }
//    }
//
//
//    private static class StackOverflowAnswerResponse {
//        public List<Answer> items;
//    }
//
//    private static class StackOverflowCommentResponse {
//        public List<Comment> items;
//    }
//
//    private static class Answer {
//        public long answerId;
//        public String body;
//    }
//
//    private static class Comment {
//        public long commentId;
//        public String body;
//    }
}
